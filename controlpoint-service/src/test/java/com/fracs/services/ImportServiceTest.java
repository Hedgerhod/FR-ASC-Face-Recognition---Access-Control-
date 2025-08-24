package com.fracs.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import com.fracs.messaging.ImportJobProducer;
import com.fracs.models.dtos.ImportJobMessage;
import com.fracs.models.dtos.ImportResultDTO;
import com.fracs.models.dtos.ValidationResult;

import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.requests.ControlPointRequest;

@ExtendWith(MockitoExtension.class)
class ImportServiceTest {

  @Mock
  private ControlPointService controlPointService;

  @Mock
  private ExcelService excelService;

  @Mock
  private ImportJobProducer importJobProducer;

  @InjectMocks
  private ImportService importService;

  private MultipartFile testFile;
  private List<ControlPointRequest> validControlPoints;
  private List<ControlPointDTO> importedControlPoints;
  private ValidationResult validValidationResult;
  private ValidationResult invalidValidationResult;

  @BeforeEach
  void setUp() {
    setupTestData();
  }

  private void setupTestData() {
    // Test file
    testFile = new MockMultipartFile(
        "file",
        "test.xlsx",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "test content".getBytes());

    // Valid control points
    ControlPointRequest request1 = new ControlPointRequest();
    request1.setName("Control Point 1");
    request1.setLocation("Location 1");
    request1.setDescription("Description 1");
    request1.setCustomerPackageID(1L);

    ControlPointRequest request2 = new ControlPointRequest();
    request2.setName("Control Point 2");
    request2.setLocation("Location 2");
    request2.setDescription("Description 2");
    request2.setCustomerPackageID(1L);

    validControlPoints = Arrays.asList(request1, request2);

    // Imported control points
    ControlPointDTO dto1 = new ControlPointDTO();
    dto1.setId(1L);
    dto1.setName("Control Point 1");
    dto1.setLocation("Location 1");
    dto1.setDescription("Description 1");

    ControlPointDTO dto2 = new ControlPointDTO();
    dto2.setId(2L);
    dto2.setName("Control Point 2");
    dto2.setLocation("Location 2");
    dto2.setDescription("Description 2");

    importedControlPoints = Arrays.asList(dto1, dto2);

    // Valid validation result
    validValidationResult = new ValidationResult(true, validControlPoints, null, 0);

    // Invalid validation result
    ByteArrayInputStream errorFile = new ByteArrayInputStream("error file content".getBytes());
    invalidValidationResult = new ValidationResult(false, Arrays.asList(), errorFile, 2);
  }

  @Test
  void testSubmitImportJobToQueue_success() throws IOException {
    // Given
    Long customerPackageId = 1L;
    doNothing().when(importJobProducer).enqueueImportJob(any(ImportJobMessage.class));

    // When
    String jobId = importService.submitImportJobToQueue(testFile, customerPackageId);

    // Then
    assertNotNull(jobId);
    assertFalse(jobId.isEmpty());
    verify(importJobProducer).enqueueImportJob(argThat(message -> message.getJobId().equals(jobId) &&
        message.getCustomerPackageId().equals(customerPackageId) &&
        message.getFileName().equals("test.xlsx") &&
        Arrays.equals(message.getFileData(), "test content".getBytes())));
  }

  @Test
  void testSubmitImportJobToQueue_withNullCustomerPackageId() throws IOException {
    // Given
    doNothing().when(importJobProducer).enqueueImportJob(any(ImportJobMessage.class));

    // When
    String jobId = importService.submitImportJobToQueue(testFile, null);

    // Then
    assertNotNull(jobId);
    verify(importJobProducer).enqueueImportJob(argThat(message -> message.getCustomerPackageId() == null));
  }

  @Test
  void testSubmitImportJobToQueue_producerException() throws IOException {
    // Given
    Long customerPackageId = 1L;
    doThrow(new RuntimeException("Queue error")).when(importJobProducer).enqueueImportJob(any(ImportJobMessage.class));

    // When & Then
    assertThrows(RuntimeException.class, () -> {
      importService.submitImportJobToQueue(testFile, customerPackageId);
    });
  }

  @Test
  void testSubmitImportJobToQueue_fileIOException() throws IOException {
    // Given
    MultipartFile errorFile = mock(MultipartFile.class);
    when(errorFile.getOriginalFilename()).thenReturn("test.xlsx");
    when(errorFile.getBytes()).thenThrow(new IOException("File read error"));

    // When & Then
    assertThrows(IOException.class, () -> {
      importService.submitImportJobToQueue(errorFile, 1L);
    });
  }

  @Test
  void testProcessExcelFileDirectly_validFile_success() throws Exception {
    // Given
    Long customerPackageId = 1L;
    when(excelService.validateExcelFile(testFile, customerPackageId)).thenReturn(validValidationResult);
    when(controlPointService.importControlPoints(validControlPoints)).thenReturn(importedControlPoints);

    // When
    CompletableFuture<ImportResultDTO> future = importService.processExcelFileDirectly(testFile, customerPackageId);
    ImportResultDTO result = future.get();

    // Then
    assertNotNull(result);
    assertTrue(result.isSuccess());
    assertEquals("Successfully imported 2 control points", result.getMessage());
    assertEquals(2, result.getImportedPoints().size());
    assertEquals("Control Point 1", result.getImportedPoints().get(0).getName());
    assertEquals("Control Point 2", result.getImportedPoints().get(1).getName());
    assertNull(result.getErrorFile());
    assertEquals(0, result.getErrorCount());

    verify(excelService).validateExcelFile(testFile, customerPackageId);
    verify(controlPointService).importControlPoints(validControlPoints);
  }

  @Test
  void testProcessExcelFileDirectly_invalidFile_returnsErrors() throws Exception {
    // Given
    Long customerPackageId = 1L;
    when(excelService.validateExcelFile(testFile, customerPackageId)).thenReturn(invalidValidationResult);

    // When
    CompletableFuture<ImportResultDTO> future = importService.processExcelFileDirectly(testFile, customerPackageId);
    ImportResultDTO result = future.get();

    // Then
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals("Validation errors found in Excel file", result.getMessage());
    assertEquals(2, result.getErrorCount());
    assertNotNull(result.getErrorFile());
    assertNull(result.getImportedPoints());

    verify(excelService).validateExcelFile(testFile, customerPackageId);
    verify(controlPointService, never()).importControlPoints(any());
  }

  @Test
  void testProcessExcelFileDirectly_emptyValidControlPoints() throws Exception {
    // Given
    Long customerPackageId = 1L;
    ValidationResult emptyValidResult = new ValidationResult(true, Arrays.asList(), null, 0);
    when(excelService.validateExcelFile(testFile, customerPackageId)).thenReturn(emptyValidResult);
    when(controlPointService.importControlPoints(Arrays.asList())).thenReturn(Arrays.asList());

    // When
    CompletableFuture<ImportResultDTO> future = importService.processExcelFileDirectly(testFile, customerPackageId);
    ImportResultDTO result = future.get();

    // Then
    assertNotNull(result);
    assertTrue(result.isSuccess());
    assertEquals("Successfully imported 0 control points", result.getMessage());
    assertTrue(result.getImportedPoints().isEmpty());
    assertEquals(0, result.getErrorCount());

    verify(excelService).validateExcelFile(testFile, customerPackageId);
    verify(controlPointService).importControlPoints(Arrays.asList());
  }

  @Test
  void testProcessExcelFileDirectly_excelServiceException() throws Exception {
    // Given
    Long customerPackageId = 1L;
    when(excelService.validateExcelFile(testFile, customerPackageId))
        .thenThrow(new IOException("Excel validation error"));

    // When
    CompletableFuture<ImportResultDTO> future = importService.processExcelFileDirectly(testFile, customerPackageId);

    // Then
    assertTrue(future.isCompletedExceptionally());

    // Verify exception is the expected one
    assertThrows(Exception.class, () -> future.get());

    verify(excelService).validateExcelFile(testFile, customerPackageId);
    verify(controlPointService, never()).importControlPoints(any());
  }

  @Test
  void testProcessExcelFileDirectly_controlPointServiceException() throws Exception {
    // Given
    Long customerPackageId = 1L;
    when(excelService.validateExcelFile(testFile, customerPackageId)).thenReturn(validValidationResult);
    when(controlPointService.importControlPoints(validControlPoints))
        .thenThrow(new RuntimeException("Import error"));

    // When
    CompletableFuture<ImportResultDTO> future = importService.processExcelFileDirectly(testFile, customerPackageId);

    // Then
    assertTrue(future.isCompletedExceptionally());

    // Verify exception is the expected one
    assertThrows(Exception.class, () -> future.get());

    verify(excelService).validateExcelFile(testFile, customerPackageId);
    verify(controlPointService).importControlPoints(validControlPoints);
  }

  @Test
  void testProcessExcelFileDirectly_nullCustomerPackageId() throws Exception {
    // Given
    when(excelService.validateExcelFile(testFile, null)).thenReturn(validValidationResult);
    when(controlPointService.importControlPoints(validControlPoints)).thenReturn(importedControlPoints);

    // When
    CompletableFuture<ImportResultDTO> future = importService.processExcelFileDirectly(testFile, null);
    ImportResultDTO result = future.get();

    // Then
    assertNotNull(result);
    assertTrue(result.isSuccess());
    assertEquals(2, result.getImportedPoints().size());

    verify(excelService).validateExcelFile(testFile, null);
    verify(controlPointService).importControlPoints(validControlPoints);
  }

  @Test
  void testProcessExcelFileDirectly_largeFile() throws Exception {
    // Given
    Long customerPackageId = 1L;

    // Create a large list of control points
    ControlPointRequest[] requests = new ControlPointRequest[100];
    ControlPointDTO[] dtos = new ControlPointDTO[100];

    for (int i = 0; i < 100; i++) {
      requests[i] = new ControlPointRequest();
      requests[i].setName("Control Point " + i);
      requests[i].setCustomerPackageID(customerPackageId);

      dtos[i] = new ControlPointDTO();
      dtos[i].setId((long) i);
      dtos[i].setName("Control Point " + i);
    }

    List<ControlPointRequest> largeRequestList = Arrays.asList(requests);
    List<ControlPointDTO> largeDtoList = Arrays.asList(dtos);
    ValidationResult largeValidResult = new ValidationResult(true, largeRequestList, null, 0);

    when(excelService.validateExcelFile(testFile, customerPackageId)).thenReturn(largeValidResult);
    when(controlPointService.importControlPoints(largeRequestList)).thenReturn(largeDtoList);

    // When
    CompletableFuture<ImportResultDTO> future = importService.processExcelFileDirectly(testFile, customerPackageId);
    ImportResultDTO result = future.get();

    // Then
    assertNotNull(result);
    assertTrue(result.isSuccess());
    assertEquals("Successfully imported 100 control points", result.getMessage());
    assertEquals(100, result.getImportedPoints().size());

    verify(excelService).validateExcelFile(testFile, customerPackageId);
    verify(controlPointService).importControlPoints(largeRequestList);
  }

  @Test
  void testProcessExcelFileDirectly_withComplexErrorValidation() throws Exception {
    // Given
    Long customerPackageId = 1L;
    ValidationResult complexErrorResult = new ValidationResult(
        false,
        Arrays.asList(),
        new ByteArrayInputStream("complex error file".getBytes()),
        5);
    when(excelService.validateExcelFile(testFile, customerPackageId)).thenReturn(complexErrorResult);

    // When
    CompletableFuture<ImportResultDTO> future = importService.processExcelFileDirectly(testFile, customerPackageId);
    ImportResultDTO result = future.get();

    // Then
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals("Validation errors found in Excel file", result.getMessage());
    assertEquals(5, result.getErrorCount());
    assertNotNull(result.getErrorFile());

    verify(excelService).validateExcelFile(testFile, customerPackageId);
    verify(controlPointService, never()).importControlPoints(any());
  }
}
