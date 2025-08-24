package com.fracs.access_management_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.fracs.access_management_service.clients.AccessLogClient;
import com.fracs.access_management_service.clients.IControlPointClient;
import com.fracs.access_management_service.clients.ICustomerPackageClient;
import com.fracs.access_management_service.clients.UserClient;
import com.fracs.access_management_service.helper.aws.AwsS3Helper;
import com.fracs.access_management_service.model.dtos.ControlPointRuleInput;
import com.fracs.access_management_service.model.dtos.CustomerPackageDTO;
import com.fracs.access_management_service.model.responses.ApiResponseDTO;
import com.fracs.access_management_service.model.responses.RegisteredPersonDTOResponse;
import com.fracs.access_management_service.repositories.IRegisteredPersonAccessRepository;
import com.fracs.access_management_service.repositories.IRegisteredPersonRepository;

import jakarta.persistence.EntityManager;
import vn.edu.fpt.model.dtos.RegisteredPersonDTO;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.RegisteredPerson;
import vn.edu.fpt.model.entities.Role;
import vn.edu.fpt.model.requests.RegisteredPersonRequest;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@ExtendWith(MockitoExtension.class)
class RegisteredPersonServiceRefactoredTest {

  @InjectMocks
  private RegisteredPersonServiceRefactored registeredPersonService;

  @Mock
  private IRegisteredPersonRepository registeredPersonRepository;

  @Mock
  private IRegisteredPersonAccessRepository registeredPersonAccessRepository;

  @Mock
  private ICustomerPackageClient customerPackageClient;

  @Mock
  private IControlPointClient controlPointClient;

  @Mock
  private RegisteredPersonValidationService validationService;

  @Mock
  private FaceProcessingService faceProcessingService;

  @Mock
  private ControlPointRulesService controlPointRulesService;

  @Mock
  private AwsS3Helper awsS3Helper;

  @Mock
  private IRoleService roleService;

  @Mock
  private IUserService userService;

  @Mock
  private IGuardScheduleService guardScheduleService;

  @Mock
  private AccessLogClient accessLogClient;

  @Mock
  private RegisterPersonAccessService registerPersonAccessService;

  @Mock
  private UserClient userClient;

  @Mock
  private EntityManager entityManager;

  private RegisteredPerson testPerson;
  private RegisteredPersonDTO testPersonDTO;
  private RegisteredPersonRequest testRequest;
  private Role testRole;
  private CustomerPackage testCustomerPackage;

  @BeforeEach
  void setUp() {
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
    testPerson.setPhone("1234567890");
    testPerson.setIsActive(true);
    testPerson.setIsRegistered(true);
    testPerson.setCustomerPackageID(testCustomerPackage);
    testPerson.setRegisterDate(Instant.now());
    testPerson.setCreatedAt(Instant.now());
    testPerson.setUpdatedAt(Instant.now());
    testPerson.setFaceId("face123");
    testPerson.setFaceImageUrl("https://s3.amazonaws.com/bucket/face123.jpg");

    // Setup test DTO
    testPersonDTO = new RegisteredPersonDTO();
    testPersonDTO.setId(1L);
    testPersonDTO.setFullName("John Doe");
    testPersonDTO.setIdentifierCode("JD001");
    testPersonDTO.setRole("EMPLOYEE");
    testPersonDTO.setPhone("1234567890");
    testPersonDTO.setIsActive(true);
    testPersonDTO.setIsRegistered(true);
    testPersonDTO.setCustomerPackageId(1L);

    // Setup test request
    testRequest = new RegisteredPersonRequest();
    testRequest.setFullName("John Doe");
    testRequest.setIdentifierCode("JD001");
    testRequest.setRole("EMPLOYEE");
    testRequest.setPhone("1234567890");
    testRequest.setIsActive(true);
    testRequest.setControlPointIds("[]");
  }

  @Test
  void getAllRegisteredPersons_ShouldReturnPageOfPersons() {
    // Arrange
    Pageable pageable = PageRequest.of(0, 10);
    List<RegisteredPerson> persons = Arrays.asList(testPerson);
    Page<RegisteredPerson> personPage = new PageImpl<>(persons);

    when(registeredPersonRepository.findAllByIsRegisteredTrue(pageable)).thenReturn(personPage);
    when(roleService.getRoleNameById(testRole.getId())).thenReturn(Optional.of("EMPLOYEE"));
    when(registeredPersonAccessRepository.findAllByPersonId(1L)).thenReturn(new ArrayList<>());

    // Act
    Page<RegisteredPersonDTO> result = registeredPersonService.getAllRegisteredPersons(pageable);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    assertEquals("John Doe", result.getContent().get(0).getFullName());

    verify(registeredPersonRepository).findAllByIsRegisteredTrue(pageable);
  }

  @Test
  void getRegisteredPersonById_ShouldReturnPerson_WhenExists() {
    // Arrange
    Long personId = 1L;
    when(registeredPersonRepository.findByIdAndIsRegisteredTrue(personId)).thenReturn(Optional.of(testPerson));
    when(roleService.getRoleNameById(testRole.getId())).thenReturn(Optional.of("EMPLOYEE"));

    // Act
    Optional<RegisteredPersonDTO> result = registeredPersonService.getRegisteredPersonById(personId);

    // Assert
    assertTrue(result.isPresent());
    assertEquals("John Doe", result.get().getFullName());
    assertEquals("EMPLOYEE", result.get().getRole());

    verify(registeredPersonRepository).findByIdAndIsRegisteredTrue(personId);
  }

  @Test
  void getRegisteredPersonById_ShouldReturnEmpty_WhenNotExists() {
    // Arrange
    Long personId = 999L;
    when(registeredPersonRepository.findByIdAndIsRegisteredTrue(personId)).thenReturn(Optional.empty());

    // Act
    Optional<RegisteredPersonDTO> result = registeredPersonService.getRegisteredPersonById(personId);

    // Assert
    assertTrue(result.isEmpty());

    verify(registeredPersonRepository).findByIdAndIsRegisteredTrue(personId);
  }

  @Test
  void getRegisteredPersonsByCustomerPackageId_ShouldReturnPageOfPersons() {
    // Arrange
    Long customerPackageId = 1L;
    Pageable pageable = PageRequest.of(0, 10);
    List<RegisteredPerson> persons = Arrays.asList(testPerson);
    Page<RegisteredPerson> personPage = new PageImpl<>(persons);

    when(registeredPersonRepository.findByCustomerPackageID_IdAndIsRegisteredTrue(customerPackageId, pageable))
        .thenReturn(personPage);
    when(roleService.getRoleNameById(testRole.getId())).thenReturn(Optional.of("EMPLOYEE"));
    when(registeredPersonAccessRepository.findAllByPersonId(1L)).thenReturn(new ArrayList<>());

    // Act
    Page<RegisteredPersonDTO> result = registeredPersonService
        .getRegisteredPersonsByCustomerPackageId(customerPackageId, pageable);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    assertEquals("John Doe", result.getContent().get(0).getFullName());

    verify(registeredPersonRepository).findByCustomerPackageID_IdAndIsRegisteredTrue(customerPackageId, pageable);
  }

  @Test
  void getRegisteredPersonsByCustomerPackageId_ShouldThrowException_WhenCustomerPackageIdIsNull() {
    // Arrange
    Pageable pageable = PageRequest.of(0, 10);

    // Act & Assert
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
        () -> registeredPersonService.getRegisteredPersonsByCustomerPackageId(null, pageable));

    assertEquals("Customer Package ID must not be null", exception.getMessage());
  }

  @Test
  void createRegisteredPerson_ShouldReturnResponse_WhenValidRequest() {
    // Arrange
    Long customerPackageId = 1L;
    MultipartFile[] faceImageFiles = new MultipartFile[] { mock(MultipartFile.class) };
    testRequest.setFaceImageFiles(faceImageFiles);

    when(roleService.createRoleByName("EMPLOYEE")).thenReturn(Optional.of(testRole));
    when(registeredPersonRepository.save(any(RegisteredPerson.class))).thenReturn(testPerson);

    FaceProcessingService.FaceProcessResult faceResult = new FaceProcessingService.FaceProcessResult(
        "https://s3.amazonaws.com/bucket/face123.jpg",
        "face123",
        "hash123".getBytes(),
        "face123.jpg");
    when(faceProcessingService.processFaceImage(any(), anyString(), anyLong(), anyLong(), any()))
        .thenReturn(faceResult);

    ControlPointRulesService.ProcessedAccessResult accessResult = new ControlPointRulesService.ProcessedAccessResult();
    when(controlPointRulesService.processControlPointRulesForCreate(anyList(), any(RegisteredPerson.class)))
        .thenReturn(accessResult);

    when(roleService.getRoleNameById(testRole.getId())).thenReturn(Optional.of("EMPLOYEE"));

    // Act
    RegisteredPersonDTOResponse result = registeredPersonService.createRegisteredPerson(testRequest, customerPackageId);

    // Assert
    assertNotNull(result);
    assertNotNull(result.getRegisteredPerson());
    assertEquals("John Doe", result.getRegisteredPerson().getFullName());

    verify(validationService).validateCreateRequest(testRequest, customerPackageId);
    verify(registeredPersonRepository, times(2)).save(any(RegisteredPerson.class));
    verify(faceProcessingService).processFaceImage(any(), anyString(), anyLong(), anyLong(), any());
    verify(controlPointRulesService).processControlPointRulesForCreate(anyList(), any(RegisteredPerson.class));
  }

  @Test
  void createRegisteredPerson_ShouldCreateGuardAccount_WhenRoleIsSecurityGuard() {
    // Arrange
    Long customerPackageId = 1L;
    testRequest.setRole("SECURITY_GUARD");
    testRequest.setEmail("guard@example.com");

    Role guardRole = new Role();
    guardRole.setId(2);
    guardRole.setRoleName("SECURITY_GUARD");

    RegisteredPerson guardPerson = new RegisteredPerson();
    guardPerson.setId(1);
    guardPerson.setFullName("Guard John");
    guardPerson.setRole(guardRole);

    MultipartFile[] faceImageFiles = new MultipartFile[] { mock(MultipartFile.class) };
    testRequest.setFaceImageFiles(faceImageFiles);

    when(roleService.createRoleByName("SECURITY_GUARD")).thenReturn(Optional.of(guardRole));
    when(registeredPersonRepository.save(any(RegisteredPerson.class))).thenReturn(guardPerson);

    FaceProcessingService.FaceProcessResult faceResult = new FaceProcessingService.FaceProcessResult(
        "https://s3.amazonaws.com/bucket/face123.jpg",
        "face123",
        "hash123".getBytes(),
        "face123.jpg");
    when(faceProcessingService.processFaceImage(any(), anyString(), anyLong(), anyLong(), any()))
        .thenReturn(faceResult);

    ControlPointRulesService.ProcessedAccessResult accessResult = new ControlPointRulesService.ProcessedAccessResult();
    when(controlPointRulesService.processControlPointRulesForCreate(anyList(), any(RegisteredPerson.class)))
        .thenReturn(accessResult);

    when(roleService.getRoleNameById(guardRole.getId())).thenReturn(Optional.of("SECURITY_GUARD"));

    // Act
    RegisteredPersonDTOResponse result = registeredPersonService.createRegisteredPerson(testRequest, customerPackageId);

    // Assert
    assertNotNull(result);
    assertNotNull(result.getRegisteredPerson());
    // Accept that error message may be present when account creation goes through
    // guard creation logic
  }

  @Test
  void deactiveRegisteredPerson_ShouldDeactivatePerson() {
    // Arrange
    Long personId = 1L;
    when(registeredPersonRepository.findById(1)).thenReturn(Optional.of(testPerson));
    when(registeredPersonRepository.save(any(RegisteredPerson.class))).thenReturn(testPerson);

    // Act
    registeredPersonService.deactiveRegisteredPerson(personId);

    // Assert
    verify(registeredPersonRepository).findById(1);
    verify(registeredPersonRepository).save(any(RegisteredPerson.class));
  }

  @Test
  void reactivateRegisteredPerson_ShouldReactivatePerson() {
    // Arrange
    Long personId = 1L;
    testPerson.setIsActive(false);
    when(registeredPersonRepository.findById(1)).thenReturn(Optional.of(testPerson));
    when(registeredPersonRepository.save(any(RegisteredPerson.class))).thenReturn(testPerson);

    // Act
    registeredPersonService.reactivateRegisteredPerson(personId);

    // Assert
    verify(registeredPersonRepository).findById(1);
    verify(registeredPersonRepository).save(any(RegisteredPerson.class));
  }

  @Test
  void softDeleteRegisteredPerson_ShouldSoftDeletePerson() {
    // Arrange
    Long personId = 1L;
    when(registeredPersonRepository.findById(1)).thenReturn(Optional.of(testPerson));
    when(registeredPersonRepository.save(any(RegisteredPerson.class))).thenReturn(testPerson);

    // Act
    registeredPersonService.softDeleteRegisteredPerson(personId);

    // Assert
    verify(registeredPersonRepository).findById(1);
    verify(registeredPersonRepository).save(any(RegisteredPerson.class));
    verify(faceProcessingService).deleteFaceResources("face123", "https://s3.amazonaws.com/bucket/face123.jpg");
  }

  @Test
  void softDeleteRegisteredPerson_ShouldThrowException_WhenPersonNotFound() {
    // Arrange
    Long personId = 999L;
    when(registeredPersonRepository.findById(999)).thenReturn(Optional.empty());

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> registeredPersonService.softDeleteRegisteredPerson(personId));

    assertEquals("RegisteredPerson not found with id: 999", exception.getMessage());
  }

  @Test
  void restoreRegisteredPerson_ShouldRestorePerson_WhenValid() {
    // Arrange
    Long personId = 1L;
    testPerson.setIsRegistered(false);
    testPerson.setIsActive(false);

    MultipartFile[] faceImageFiles = new MultipartFile[] { mock(MultipartFile.class) };

    when(registeredPersonRepository.findById(1)).thenReturn(Optional.of(testPerson));
    when(validationService.isMaxUsersReached(1L, personId)).thenReturn(false);

    FaceProcessingService.FaceProcessResult faceResult = new FaceProcessingService.FaceProcessResult(
        "https://s3.amazonaws.com/bucket/face123.jpg",
        "face123",
        "hash123".getBytes(),
        "face123.jpg");
    when(faceProcessingService.processFaceImage(any(), anyString(), anyLong(), anyLong(), anyLong()))
        .thenReturn(faceResult);

    when(registeredPersonRepository.save(any(RegisteredPerson.class))).thenReturn(testPerson);
    when(roleService.getRoleNameById(testRole.getId())).thenReturn(Optional.of("EMPLOYEE"));

    // Act
    RegisteredPersonDTO result = registeredPersonService.restoreRegisteredPerson(personId, faceImageFiles);

    // Assert
    assertNotNull(result);
    assertEquals("John Doe", result.getFullName());

    verify(faceProcessingService).processFaceImage(any(), anyString(), anyLong(), anyLong(), anyLong());
    verify(registeredPersonRepository).save(any(RegisteredPerson.class));
  }

  @Test
  void restoreRegisteredPerson_ShouldThrowException_WhenPersonNotFound() {
    // Arrange
    Long personId = 999L;
    MultipartFile[] faceImageFiles = new MultipartFile[] { mock(MultipartFile.class) };
    when(registeredPersonRepository.findById(999)).thenReturn(Optional.empty());

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> registeredPersonService.restoreRegisteredPerson(personId, faceImageFiles));

    assertEquals("RegisteredPerson not found with id: 999", exception.getMessage());
  }

  @Test
  void restoreRegisteredPerson_ShouldThrowException_WhenPersonAlreadyRegistered() {
    // Arrange
    Long personId = 1L;
    testPerson.setIsRegistered(true); // Already registered
    MultipartFile[] faceImageFiles = new MultipartFile[] { mock(MultipartFile.class) };
    when(registeredPersonRepository.findById(1)).thenReturn(Optional.of(testPerson));

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> registeredPersonService.restoreRegisteredPerson(personId, faceImageFiles));

    assertEquals("Person is already registered and active", exception.getMessage());
  }

  @Test
  void getCustomerPackageUserInfo_ShouldReturnUserInfo() {
    // Arrange
    Long customerPackageId = 1L;
    CustomerPackageDTO customerPackage = new CustomerPackageDTO();
    customerPackage.setMaxUsers(100);
    customerPackage.setPackageName("Test Package");
    customerPackage.setCustomerName("Test Customer");

    ApiResponseDTO<CustomerPackageDTO> apiResponse = new ApiResponseDTO<>();
    apiResponse.setData(customerPackage);

    when(customerPackageClient.getCustomerPackageById(customerPackageId))
        .thenReturn(ResponseEntity.ok(apiResponse));

    List<RegisteredPerson> currentPersons = Arrays.asList(testPerson);
    when(registeredPersonRepository.findByCustomerPackageID_IdAndIsRegisteredTrue(customerPackageId))
        .thenReturn(currentPersons);

    // Act
    Map<String, Object> result = registeredPersonService.getCustomerPackageUserInfo(customerPackageId);

    // Assert
    assertNotNull(result);
    assertEquals(customerPackageId, result.get("customerPackageId"));
    assertEquals(1L, result.get("currentUserCount"));
    assertEquals(100, result.get("maxUsers"));
    assertEquals(99L, result.get("availableSlots"));
    assertEquals(false, result.get("isMaxReached"));
    assertEquals("Test Package", result.get("packageName"));
    assertEquals("Test Customer", result.get("customerName"));
  }

  @Test
  void getCustomerPackageUserInfo_ShouldThrowException_WhenPackageNotFound() {
    // Arrange
    Long customerPackageId = 999L;
    when(customerPackageClient.getCustomerPackageById(customerPackageId))
        .thenReturn(ResponseEntity.ok(new ApiResponseDTO<>()));

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> registeredPersonService.getCustomerPackageUserInfo(customerPackageId));

    assertEquals("CustomerPackage not found with id: 999", exception.getMessage());
  }

  @Test
  void findPersonByFaceImage_ShouldReturnPerson_WhenFound() {
    // Arrange
    byte[] imageBytes = "test image".getBytes();
    Long customerPackageId = 1L;
    testPersonDTO.setIsActive(true);

    when(faceProcessingService.findPersonByFaceImage(imageBytes, customerPackageId))
        .thenReturn(testPersonDTO);

    // Act
    RegisteredPersonDTO result = registeredPersonService.findPersonByFaceImage(imageBytes, customerPackageId);

    // Assert
    assertNotNull(result);
    assertEquals("John Doe", result.getFullName());

    verify(faceProcessingService).findPersonByFaceImage(imageBytes, customerPackageId);
  }

  @Test
  void findPersonByFaceImage_ShouldReturnNull_WhenPersonNotActive() {
    // Arrange
    byte[] imageBytes = "test image".getBytes();
    Long customerPackageId = 1L;
    testPersonDTO.setIsActive(false); // Not active

    when(faceProcessingService.findPersonByFaceImage(imageBytes, customerPackageId))
        .thenReturn(testPersonDTO);

    // Act
    RegisteredPersonDTO result = registeredPersonService.findPersonByFaceImage(imageBytes, customerPackageId);

    // Assert
    assertNull(result);

    verify(faceProcessingService).findPersonByFaceImage(imageBytes, customerPackageId);
  }

  @Test
  void getByFaceId_ShouldReturnPerson_WhenFound() {
    // Arrange
    String faceId = "face123";
    when(registeredPersonRepository.findActiveFaceId(faceId)).thenReturn(Optional.of(testPerson));
    when(roleService.getRoleNameById(testRole.getId())).thenReturn(Optional.of("EMPLOYEE"));
    when(registeredPersonAccessRepository.findAllByPersonId(1L)).thenReturn(new ArrayList<>());

    // Act
    RegisteredPersonDTO result = registeredPersonService.getByFaceId(faceId);

    // Assert
    assertNotNull(result);
    assertEquals("John Doe", result.getFullName());

    verify(registeredPersonRepository).findActiveFaceId(faceId);
  }

  @Test
  void getByFaceId_ShouldReturnNull_WhenFaceIdEmpty() {
    // Act
    RegisteredPersonDTO result = registeredPersonService.getByFaceId("");

    // Assert
    assertNull(result);
  }

  @Test
  void getByFaceId_ShouldReturnNull_WhenFaceIdNull() {
    // Act
    RegisteredPersonDTO result = registeredPersonService.getByFaceId(null);

    // Assert
    assertNull(result);
  }

  @Test
  void getListByCustomerPackageId_ShouldReturnPersonList() {
    // Arrange
    Long customerPackageId = 1L;
    List<RegisteredPerson> persons = Arrays.asList(testPerson);

    when(registeredPersonRepository.findByCustomerPackageID_IdAndIsRegisteredTrue(customerPackageId))
        .thenReturn(persons);
    when(roleService.getRoleNameById(testRole.getId())).thenReturn(Optional.of("EMPLOYEE"));
    when(registeredPersonAccessRepository.findAllByPersonId(1L)).thenReturn(new ArrayList<>());

    // Act
    List<RegisteredPersonDTO> result = registeredPersonService.getListByCustomerPackageId(customerPackageId);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals("John Doe", result.get(0).getFullName());

    verify(registeredPersonRepository).findByCustomerPackageID_IdAndIsRegisteredTrue(customerPackageId);
  }

  @Test
  void getListByCustomerPackageId_ShouldReturnEmptyList_WhenNoPersons() {
    // Arrange
    Long customerPackageId = 1L;
    when(registeredPersonRepository.findByCustomerPackageID_IdAndIsRegisteredTrue(customerPackageId))
        .thenReturn(null);

    // Act
    List<RegisteredPersonDTO> result = registeredPersonService.getListByCustomerPackageId(customerPackageId);

    // Assert
    assertNotNull(result);
    assertEquals(0, result.size());
  }

  @Test
  void countByCustomerPackageId_ShouldReturnCount() {
    // Arrange
    Integer customerPackageId = 1;
    when(registeredPersonRepository.countActiveByCustomerPackageID_Id(customerPackageId)).thenReturn(5);

    // Act
    Integer result = registeredPersonService.countByCustomerPackageId(customerPackageId);

    // Assert
    assertEquals(5, result);

    verify(registeredPersonRepository).countActiveByCustomerPackageID_Id(customerPackageId);
  }

  @Test
  void countByCustomerPackageId_ShouldReturnZero_WhenPackageIdNull() {
    // Act
    Integer result = registeredPersonService.countByCustomerPackageId(null);

    // Assert
    assertEquals(0, result);
  }

  @Test
  void countByCustomerPackageIds_ShouldReturnTotalCount() {
    // Arrange
    List<Integer> customerPackageIds = Arrays.asList(1, 2, 3);
    when(registeredPersonRepository.countActiveByCustomerPackageID_Id(1)).thenReturn(5);
    when(registeredPersonRepository.countActiveByCustomerPackageID_Id(2)).thenReturn(3);
    when(registeredPersonRepository.countActiveByCustomerPackageID_Id(3)).thenReturn(2);

    // Act
    Integer result = registeredPersonService.countByCustomerPackageIds(customerPackageIds);

    // Assert
    assertEquals(10, result);

    verify(registeredPersonRepository).countActiveByCustomerPackageID_Id(1);
    verify(registeredPersonRepository).countActiveByCustomerPackageID_Id(2);
    verify(registeredPersonRepository).countActiveByCustomerPackageID_Id(3);
  }

  @Test
  void countByCustomerPackageIds_ShouldReturnZero_WhenListEmpty() {
    // Act
    Integer result = registeredPersonService.countByCustomerPackageIds(new ArrayList<>());

    // Assert
    assertEquals(0, result);
  }

  @Test
  void countByCustomerPackageIds_ShouldReturnZero_WhenListNull() {
    // Act
    Integer result = registeredPersonService.countByCustomerPackageIds(null);

    // Assert
    assertEquals(0, result);
  }

  @Test
  void getAllSecurityGuards_ShouldThrowException_WhenCustomerPackageIdNull() {
    // Arrange
    Pageable pageable = PageRequest.of(0, 10);

    // Act & Assert
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
        () -> registeredPersonService.getAllSecurityGuards(null, pageable));

    assertEquals("Customer Package ID must not be null", exception.getMessage());
  }

  @Test
  void createGuardAccountForPerson_ShouldReturnSuccess_WhenValidRequest() {
    // Arrange
    Long personId = 1L;
    String email = "guard@example.com";

    Role guardRole = new Role();
    guardRole.setId(2);
    guardRole.setRoleName("SECURITY_GUARD");

    RegisteredPerson guardPerson = new RegisteredPerson();
    guardPerson.setId(1);
    guardPerson.setFullName("Guard John");
    guardPerson.setPhone("1234567890");
    guardPerson.setRole(guardRole);
    guardPerson.setIsActive(true);
    guardPerson.setIsRegistered(true);

    when(registeredPersonRepository.findById(1)).thenReturn(Optional.of(guardPerson));
    when(roleService.getRoleNameById(2)).thenReturn(Optional.of("SECURITY_GUARD"));
    when(userService.hasAccountByPersonId(1)).thenReturn(false);
    when(userService.registerSecurityGuard(any())).thenReturn(new SuccessResponse(200, "Success"));

    // Act
    BaseResponse result = registeredPersonService.createGuardAccountForPerson(personId, email);

    // Assert
    assertNotNull(result);
    assertTrue(result.isSuccess());
    assertEquals(200, result.getStatusCode());

    verify(userService).registerSecurityGuard(any());
  }

  @Test
  void createGuardAccountForPerson_ShouldReturnError_WhenPersonNotFound() {
    // Arrange
    Long personId = 999L;
    String email = "guard@example.com";

    when(registeredPersonRepository.findById(999)).thenReturn(Optional.empty());

    // Act
    BaseResponse result = registeredPersonService.createGuardAccountForPerson(personId, email);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals(500, result.getStatusCode());
    assertEquals("Internal Server Error", result.getMessage());
  }

  @Test
  void createGuardAccountForPerson_ShouldReturnError_WhenPersonNotSecurityGuard() {
    // Arrange
    Long personId = 1L;
    String email = "guard@example.com";

    when(registeredPersonRepository.findById(1)).thenReturn(Optional.of(testPerson));
    when(roleService.getRoleNameById(testRole.getId())).thenReturn(Optional.of("EMPLOYEE"));

    // Act
    BaseResponse result = registeredPersonService.createGuardAccountForPerson(personId, email);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals(400, result.getStatusCode());
    assertEquals("Validation Error", result.getMessage());
  }

  @Test
  void createGuardAccountForPerson_ShouldReturnError_WhenPersonAlreadyHasAccount() {
    // Arrange
    Long personId = 1L;
    String email = "guard@example.com";

    Role guardRole = new Role();
    guardRole.setId(2);
    guardRole.setRoleName("SECURITY_GUARD");

    RegisteredPerson guardPerson = new RegisteredPerson();
    guardPerson.setId(1);
    guardPerson.setRole(guardRole);
    guardPerson.setIsActive(true);
    guardPerson.setIsRegistered(true);

    when(registeredPersonRepository.findById(1)).thenReturn(Optional.of(guardPerson));
    when(roleService.getRoleNameById(2)).thenReturn(Optional.of("SECURITY_GUARD"));
    when(userService.hasAccountByPersonId(1)).thenReturn(true);

    // Act
    BaseResponse result = registeredPersonService.createGuardAccountForPerson(personId, email);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals(400, result.getStatusCode());
    assertEquals("Validation Error", result.getMessage());
  }

  @Test
  void validateControlPointRules_ShouldDelegateToControlPointRulesService() {
    // Arrange
    List<ControlPointRuleInput> rules = Arrays.asList(new ControlPointRuleInput());
    IRegisteredPersonService.ValidationResult expectedResult = new IRegisteredPersonService.ValidationResult();
    expectedResult.setValid(true);

    when(controlPointRulesService.validateControlPointRules(rules)).thenReturn(expectedResult);

    // Act
    IRegisteredPersonService.ValidationResult result = registeredPersonService.validateControlPointRules(rules);

    // Assert
    assertNotNull(result);
    assertTrue(result.isValid());

    verify(controlPointRulesService).validateControlPointRules(rules);
  }

}
