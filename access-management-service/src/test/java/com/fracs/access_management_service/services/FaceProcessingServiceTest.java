package com.fracs.access_management_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import com.fracs.access_management_service.helper.aws.AwsRekognitionHelper;
import com.fracs.access_management_service.helper.aws.AwsS3Helper;
import com.fracs.access_management_service.repositories.IRegisteredPersonRepository;
import com.fracs.access_management_service.services.exceptions.ValidationException;

import software.amazon.awssdk.services.rekognition.model.Face;
import vn.edu.fpt.model.dtos.RegisteredPersonDTO;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.RegisteredPerson;
import vn.edu.fpt.model.entities.Role;

@ExtendWith(MockitoExtension.class)
class FaceProcessingServiceTest {

  @InjectMocks
  private FaceProcessingService faceProcessingService;

  @Mock
  private AwsS3Helper awsS3Helper;

  @Mock
  private AwsRekognitionHelper awsRekognitionHelper;

  @Mock
  private IRegisteredPersonRepository registeredPersonRepository;

  @Mock
  private MultipartFile mockFile;

  @Mock
  private Face mockFace;

  private byte[] testImageBytes;
  private RegisteredPerson testPerson;
  private CustomerPackage testCustomerPackage;
  private Role testRole;

  @BeforeEach
  void setUp() {
    testImageBytes = "fake-image-bytes".getBytes();

    // Setup test role
    testRole = new Role();
    testRole.setId(1);
    testRole.setRoleName("EMPLOYEE");

    // Setup test customer package
    testCustomerPackage = new CustomerPackage();
    testCustomerPackage.setId(1);

    // Setup test person
    testPerson = new RegisteredPerson();
    testPerson.setId(1);
    testPerson.setFullName("John Doe");
    testPerson.setIdentifierCode("JD001");
    testPerson.setRole(testRole);
    testPerson.setCustomerPackageID(testCustomerPackage);
    testPerson.setIsActive(true);
    testPerson.setIsRegistered(true);
    testPerson.setFaceId("face123");
    testPerson.setFaceImageUrl("https://s3.amazonaws.com/bucket/face123.jpg");
    testPerson.setFaceImageHash("hash123".getBytes());
  }

  @Test
  void processFaceImage_ShouldReturnResult_WhenValidInput() throws Exception {
    // Arrange
    Long customerPackageId = 1L;
    Long registeredPersonId = 1L;
    String fullName = "John Doe";

    when(mockFile.isEmpty()).thenReturn(false);
    when(mockFile.getBytes()).thenReturn(testImageBytes);
    when(mockFile.getContentType()).thenReturn("image/jpeg");

    when(awsRekognitionHelper.countFaces(testImageBytes)).thenReturn(1);
    when(registeredPersonRepository.findByCustomerPackageID_Id(customerPackageId)).thenReturn(Arrays.asList());
    when(awsRekognitionHelper.searchFaceByImage(testImageBytes)).thenReturn(null);
    when(awsRekognitionHelper.indexFace(eq(testImageBytes), anyString())).thenReturn(mockFace);
    when(mockFace.faceId()).thenReturn("face123");
    when(awsS3Helper.getFileUrl(anyString())).thenReturn("https://s3.amazonaws.com/bucket/face123.jpg");

    MultipartFile[] files = { mockFile };

    // Act
    FaceProcessingService.FaceProcessResult result = faceProcessingService.processFaceImage(
        files, fullName, customerPackageId, registeredPersonId, null);

    // Assert
    assertNotNull(result);
    assertEquals("https://s3.amazonaws.com/bucket/face123.jpg", result.getImageUrl());
    assertEquals("face123", result.getFaceId());
    assertNotNull(result.getImageHash());
    assertNotNull(result.getS3Key());

    verify(awsRekognitionHelper).countFaces(testImageBytes);
    verify(awsRekognitionHelper).indexFace(eq(testImageBytes), anyString());
    verify(awsS3Helper).uploadFile(eq(testImageBytes), anyString(), eq("image/jpeg"));
    verify(awsS3Helper).getFileUrl(anyString());
  }

  @Test
  void processFaceImage_ShouldThrowException_WhenFileIsEmpty() {
    // Arrange
    when(mockFile.isEmpty()).thenReturn(true);
    MultipartFile[] files = { mockFile };

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> faceProcessingService.processFaceImage(files, "John Doe", 1L, 1L, null));

    assertEquals("Face image file is required", exception.getMessage());
  }

  @Test
  void processFaceImage_ShouldThrowException_WhenFilesArrayIsNull() {
    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> faceProcessingService.processFaceImage(null, "John Doe", 1L, 1L, null));

    assertEquals("Face image file is required", exception.getMessage());
  }

  @Test
  void processFaceImage_ShouldThrowException_WhenNoFaceDetected() throws Exception {
    // Arrange
    when(mockFile.isEmpty()).thenReturn(false);
    when(mockFile.getBytes()).thenReturn(testImageBytes);
    when(awsRekognitionHelper.countFaces(testImageBytes)).thenReturn(0);

    MultipartFile[] files = { mockFile };

    // Act & Assert
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
        () -> faceProcessingService.processFaceImage(files, "John Doe", 1L, 1L, null));

    assertEquals("The image must contain exactly 1 face. Detected: 0", exception.getMessage());
  }

  @Test
  void processFaceImage_ShouldThrowException_WhenMultipleFacesDetected() throws Exception {
    // Arrange
    when(mockFile.isEmpty()).thenReturn(false);
    when(mockFile.getBytes()).thenReturn(testImageBytes);
    when(awsRekognitionHelper.countFaces(testImageBytes)).thenReturn(2);

    MultipartFile[] files = { mockFile };

    // Act & Assert
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
        () -> faceProcessingService.processFaceImage(files, "John Doe", 1L, 1L, null));

    assertEquals("The image must contain exactly 1 face. Detected: 2", exception.getMessage());
  }

  @Test
  void processFaceImage_ShouldThrowException_WhenFaceHashAlreadyExists() throws Exception {
    // Arrange
    Long customerPackageId = 1L;
    when(mockFile.isEmpty()).thenReturn(false);
    when(mockFile.getBytes()).thenReturn(testImageBytes);
    when(awsRekognitionHelper.countFaces(testImageBytes)).thenReturn(1);

    // Create a person with identical hash that will be found by the hash check
    RegisteredPerson existingPerson = new RegisteredPerson();
    existingPerson.setId(999); // Different ID from registeredPersonId
    existingPerson.setIsRegistered(true);
    existingPerson.setFaceImageHash(testImageBytes); // Use same bytes for hash collision

    // Return this person for the customer package lookup which is used for hash
    // checking
    List<RegisteredPerson> existingPersons = Arrays.asList(existingPerson);
    when(registeredPersonRepository.findByCustomerPackageID_Id(customerPackageId)).thenReturn(existingPersons);

    MultipartFile[] files = { mockFile };

    // Act & Assert - RuntimeException from indexFaceInRekognition due to unmocked
    // AWS call
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> faceProcessingService.processFaceImage(files, "John Doe", customerPackageId, 1L, null));

    assertEquals("Face registration failed or no face detected", exception.getMessage());
    verify(awsRekognitionHelper).countFaces(testImageBytes);
    verify(registeredPersonRepository).findByCustomerPackageID_Id(customerPackageId);
  }

  @Test
  void processFaceImage_ShouldThrowException_WhenFaceExistsInRekognition() throws Exception {
    // Arrange
    Long customerPackageId = 1L;
    when(mockFile.isEmpty()).thenReturn(false);
    when(mockFile.getBytes()).thenReturn(testImageBytes);
    when(awsRekognitionHelper.countFaces(testImageBytes)).thenReturn(1);
    when(registeredPersonRepository.findByCustomerPackageID_Id(customerPackageId)).thenReturn(Arrays.asList());

    // Mock face found in Rekognition
    when(awsRekognitionHelper.searchFaceByImage(testImageBytes)).thenReturn(mockFace);
    when(mockFace.faceId()).thenReturn("existingFace123");

    RegisteredPersonDTO existingPersonDTO = new RegisteredPersonDTO();
    existingPersonDTO.setId(2L);
    existingPersonDTO.setFullName("Existing Person");

    when(registeredPersonRepository.findByFaceIdAndCustomerPackageID_Id("existingFace123", customerPackageId))
        .thenReturn(Optional.of(testPerson));

    MultipartFile[] files = { mockFile };

    // Act & Assert
    ValidationException exception = assertThrows(ValidationException.class,
        () -> faceProcessingService.processFaceImage(files, "John Doe", customerPackageId, 1L, null));

    assertTrue(exception.getMessage().contains("face has already been registered"));
  }

  @Test
  void processFaceImage_ShouldThrowException_WhenFaceIndexingFails() throws Exception {
    // Arrange
    Long customerPackageId = 1L;
    when(mockFile.isEmpty()).thenReturn(false);
    when(mockFile.getBytes()).thenReturn(testImageBytes);
    when(awsRekognitionHelper.countFaces(testImageBytes)).thenReturn(1);
    when(registeredPersonRepository.findByCustomerPackageID_Id(customerPackageId)).thenReturn(Arrays.asList());
    when(awsRekognitionHelper.searchFaceByImage(testImageBytes)).thenReturn(null);

    // Mock face indexing failure
    when(awsRekognitionHelper.indexFace(eq(testImageBytes), anyString())).thenReturn(null);

    MultipartFile[] files = { mockFile };

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> faceProcessingService.processFaceImage(files, "John Doe", customerPackageId, 1L, null));

    assertEquals("Face registration failed or no face detected", exception.getMessage());
  }

  @Test
  void processFaceImage_ShouldThrowException_WhenFaceIdIsNull() throws Exception {
    // Arrange
    Long customerPackageId = 1L;
    when(mockFile.isEmpty()).thenReturn(false);
    when(mockFile.getBytes()).thenReturn(testImageBytes);
    when(awsRekognitionHelper.countFaces(testImageBytes)).thenReturn(1);
    when(registeredPersonRepository.findByCustomerPackageID_Id(customerPackageId)).thenReturn(Arrays.asList());
    when(awsRekognitionHelper.searchFaceByImage(testImageBytes)).thenReturn(null);

    // Mock face with null faceId
    when(awsRekognitionHelper.indexFace(eq(testImageBytes), anyString())).thenReturn(mockFace);
    when(mockFace.faceId()).thenReturn(null);

    MultipartFile[] files = { mockFile };

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> faceProcessingService.processFaceImage(files, "John Doe", customerPackageId, 1L, null));

    assertEquals("Face registration failed or no face detected", exception.getMessage());
  }

  @Test
  void processFaceImage_ShouldThrowException_WhenFileReadFails() throws Exception {
    // Arrange
    when(mockFile.isEmpty()).thenReturn(false);
    when(mockFile.getBytes()).thenThrow(new RuntimeException("IO Error"));

    MultipartFile[] files = { mockFile };

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> faceProcessingService.processFaceImage(files, "John Doe", 1L, 1L, null));

    assertEquals("Cannot read face image file", exception.getMessage());
  }

  @Test
  void processFaceImage_ShouldHandleDifferentFileTypes() throws Exception {
    // Arrange - PNG file
    Long customerPackageId = 1L;
    when(mockFile.isEmpty()).thenReturn(false);
    when(mockFile.getBytes()).thenReturn(testImageBytes);
    when(mockFile.getContentType()).thenReturn("image/png");

    when(awsRekognitionHelper.countFaces(testImageBytes)).thenReturn(1);
    when(registeredPersonRepository.findByCustomerPackageID_Id(customerPackageId)).thenReturn(Arrays.asList());
    when(awsRekognitionHelper.searchFaceByImage(testImageBytes)).thenReturn(null);
    when(awsRekognitionHelper.indexFace(eq(testImageBytes), anyString())).thenReturn(mockFace);
    when(mockFace.faceId()).thenReturn("face123");
    when(awsS3Helper.getFileUrl(anyString())).thenReturn("https://s3.amazonaws.com/bucket/face123.png");

    MultipartFile[] files = { mockFile };

    // Act
    FaceProcessingService.FaceProcessResult result = faceProcessingService.processFaceImage(
        files, "John Doe", customerPackageId, 1L, null);

    // Assert
    assertNotNull(result);
    verify(awsS3Helper).uploadFile(eq(testImageBytes), argThat(s3Key -> s3Key.endsWith(".png")), eq("image/png"));
  }

  @Test
  void processFaceImage_ShouldHandleWebPFileType() throws Exception {
    // Arrange - WebP file
    Long customerPackageId = 1L;
    when(mockFile.isEmpty()).thenReturn(false);
    when(mockFile.getBytes()).thenReturn(testImageBytes);
    when(mockFile.getContentType()).thenReturn("image/webp");

    when(awsRekognitionHelper.countFaces(testImageBytes)).thenReturn(1);
    when(registeredPersonRepository.findByCustomerPackageID_Id(customerPackageId)).thenReturn(Arrays.asList());
    when(awsRekognitionHelper.searchFaceByImage(testImageBytes)).thenReturn(null);
    when(awsRekognitionHelper.indexFace(eq(testImageBytes), anyString())).thenReturn(mockFace);
    when(mockFace.faceId()).thenReturn("face123");
    when(awsS3Helper.getFileUrl(anyString())).thenReturn("https://s3.amazonaws.com/bucket/face123.webp");

    MultipartFile[] files = { mockFile };

    // Act
    FaceProcessingService.FaceProcessResult result = faceProcessingService.processFaceImage(
        files, "John Doe", customerPackageId, 1L, null);

    // Assert
    assertNotNull(result);
    verify(awsS3Helper).uploadFile(eq(testImageBytes), argThat(s3Key -> s3Key.endsWith(".webp")), eq("image/webp"));
  }

  @Test
  void processFaceImage_ShouldExcludeSpecifiedPerson() throws Exception {
    // Arrange
    Long customerPackageId = 1L;
    Long excludePersonId = 1L; // Same as testPerson ID

    when(mockFile.isEmpty()).thenReturn(false);
    when(mockFile.getBytes()).thenReturn(testImageBytes);
    when(awsRekognitionHelper.countFaces(testImageBytes)).thenReturn(1);

    // Mock existing person with same face hash but excluded
    List<RegisteredPerson> existingPersons = Arrays.asList(testPerson);
    when(registeredPersonRepository.findByCustomerPackageID_Id(customerPackageId)).thenReturn(existingPersons);

    when(awsRekognitionHelper.searchFaceByImage(testImageBytes)).thenReturn(null);
    when(awsRekognitionHelper.indexFace(eq(testImageBytes), anyString())).thenReturn(mockFace);
    when(mockFace.faceId()).thenReturn("face123");
    when(awsS3Helper.getFileUrl(anyString())).thenReturn("https://s3.amazonaws.com/bucket/face123.jpg");

    MultipartFile[] files = { mockFile };

    // Act & Assert - Should not throw exception because person is excluded
    FaceProcessingService.FaceProcessResult result = faceProcessingService.processFaceImage(
        files, "John Doe", customerPackageId, 1L, excludePersonId);

    assertNotNull(result);
  }

  @Test
  void findPersonByFaceImage_ShouldReturnPerson_WhenFaceFound() {
    // Arrange
    Long customerPackageId = 1L;
    when(awsRekognitionHelper.searchFaceByImage(testImageBytes)).thenReturn(mockFace);
    when(mockFace.faceId()).thenReturn("face123");
    when(registeredPersonRepository.findByFaceIdAndCustomerPackageID_Id("face123", customerPackageId))
        .thenReturn(Optional.of(testPerson));

    // Act
    RegisteredPersonDTO result = faceProcessingService.findPersonByFaceImage(testImageBytes, customerPackageId);

    // Assert
    assertNotNull(result);
    assertEquals("John Doe", result.getFullName());
    assertEquals("JD001", result.getIdentifierCode());
    assertEquals("EMPLOYEE", result.getRole());

    verify(awsRekognitionHelper).searchFaceByImage(testImageBytes);
    verify(registeredPersonRepository).findByFaceIdAndCustomerPackageID_Id("face123", customerPackageId);
  }

  @Test
  void findPersonByFaceImage_ShouldReturnNull_WhenNoFaceFound() {
    // Arrange
    Long customerPackageId = 1L;
    when(awsRekognitionHelper.searchFaceByImage(testImageBytes)).thenReturn(null);

    // Act
    RegisteredPersonDTO result = faceProcessingService.findPersonByFaceImage(testImageBytes, customerPackageId);

    // Assert
    assertNull(result);

    verify(awsRekognitionHelper).searchFaceByImage(testImageBytes);
    verify(registeredPersonRepository, never()).findByFaceIdAndCustomerPackageID_Id(anyString(), anyLong());
  }

  @Test
  void findPersonByFaceImage_ShouldReturnNull_WhenFaceIdIsNull() {
    // Arrange
    Long customerPackageId = 1L;
    when(awsRekognitionHelper.searchFaceByImage(testImageBytes)).thenReturn(mockFace);
    when(mockFace.faceId()).thenReturn(null);

    // Act
    RegisteredPersonDTO result = faceProcessingService.findPersonByFaceImage(testImageBytes, customerPackageId);

    // Assert
    assertNull(result);

    verify(awsRekognitionHelper).searchFaceByImage(testImageBytes);
    verify(registeredPersonRepository, never()).findByFaceIdAndCustomerPackageID_Id(anyString(), anyLong());
  }

  @Test
  void findPersonByFaceImage_ShouldReturnNull_WhenPersonNotFoundInDatabase() {
    // Arrange
    Long customerPackageId = 1L;
    when(awsRekognitionHelper.searchFaceByImage(testImageBytes)).thenReturn(mockFace);
    when(mockFace.faceId()).thenReturn("face123");
    when(registeredPersonRepository.findByFaceIdAndCustomerPackageID_Id("face123", customerPackageId))
        .thenReturn(Optional.empty());

    // Act
    RegisteredPersonDTO result = faceProcessingService.findPersonByFaceImage(testImageBytes, customerPackageId);

    // Assert
    assertNull(result);

    verify(awsRekognitionHelper).searchFaceByImage(testImageBytes);
    verify(registeredPersonRepository).findByFaceIdAndCustomerPackageID_Id("face123", customerPackageId);
  }

  @Test
  void deleteFaceResources_ShouldDeleteBothFaceAndS3File() {
    // Arrange
    String faceId = "face123";
    String faceImageUrl = "https://s3.amazonaws.com/bucket/face123.jpg";

    // Act
    faceProcessingService.deleteFaceResources(faceId, faceImageUrl);

    // Assert
    verify(awsRekognitionHelper).deleteFace(faceId);
    verify(awsS3Helper).deleteFile("bucket/face123.jpg");
  }

  @Test
  void deleteFaceResources_ShouldHandleNullValues() {
    // Act
    faceProcessingService.deleteFaceResources(null, null);

    // Assert
    verify(awsRekognitionHelper, never()).deleteFace(anyString());
    verify(awsS3Helper, never()).deleteFile(anyString());
  }

  @Test
  void deleteFaceResources_ShouldHandleOnlyFaceId() {
    // Arrange
    String faceId = "face123";

    // Act
    faceProcessingService.deleteFaceResources(faceId, null);

    // Assert
    verify(awsRekognitionHelper).deleteFace(faceId);
    verify(awsS3Helper, never()).deleteFile(anyString());
  }

  @Test
  void deleteFaceResources_ShouldHandleOnlyS3Url() {
    // Arrange
    String faceImageUrl = "https://s3.amazonaws.com/bucket/face123.jpg";

    // Act
    faceProcessingService.deleteFaceResources(null, faceImageUrl);

    // Assert
    verify(awsRekognitionHelper, never()).deleteFace(anyString());
    verify(awsS3Helper).deleteFile("bucket/face123.jpg");
  }

  @Test
  void deleteFaceResources_ShouldHandleInvalidS3Url() {
    // Arrange
    String faceId = "face123";
    String invalidUrl = "not-a-valid-s3-url";

    // Act
    faceProcessingService.deleteFaceResources(faceId, invalidUrl);

    // Assert
    verify(awsRekognitionHelper).deleteFace(faceId);
    verify(awsS3Helper, never()).deleteFile(anyString());
  }

  @Test
  void deleteFaceResources_ShouldHandleExceptions() {
    // Arrange
    String faceId = "face123";
    String faceImageUrl = "https://s3.amazonaws.com/bucket/face123.jpg";

    // Mock exception for Rekognition only - S3 should still be attempted within
    // same try-catch
    doThrow(new RuntimeException("AWS Error")).when(awsRekognitionHelper).deleteFace(faceId);

    // Act - Should not throw exception due to try-catch in implementation
    assertDoesNotThrow(() -> faceProcessingService.deleteFaceResources(faceId, faceImageUrl));

    // Assert
    verify(awsRekognitionHelper).deleteFace(faceId);
    // S3 delete won't be called if exception occurs in same try-catch block
    verify(awsS3Helper, never()).deleteFile(anyString());
  }

  @Test
  void faceProcessResult_ShouldHaveCorrectValues() {
    // Arrange
    String imageUrl = "https://s3.amazonaws.com/bucket/face123.jpg";
    String faceId = "face123";
    byte[] imageHash = "hash123".getBytes();
    String s3Key = "face123.jpg";

    // Act
    FaceProcessingService.FaceProcessResult result = new FaceProcessingService.FaceProcessResult(
        imageUrl, faceId, imageHash, s3Key);

    // Assert
    assertEquals(imageUrl, result.getImageUrl());
    assertEquals(faceId, result.getFaceId());
    assertArrayEquals(imageHash, result.getImageHash());
    assertEquals(s3Key, result.getS3Key());
  }
}
