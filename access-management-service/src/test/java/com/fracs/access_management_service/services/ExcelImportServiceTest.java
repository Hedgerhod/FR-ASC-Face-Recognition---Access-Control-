package com.fracs.access_management_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import com.fracs.access_management_service.model.dtos.ImportResultDTO;

@ExtendWith(MockitoExtension.class)
class ExcelImportServiceTest {

  @InjectMocks
  private ExcelImportService excelImportService;

  private static final Integer CUSTOMER_PACKAGE_ID = 1;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);
  }

  // Helper method to create a mock Excel file
  private MultipartFile createMockExcelFile(String filename, boolean isValid) throws IOException {
    MultipartFile mockFile = mock(MultipartFile.class);
    when(mockFile.getOriginalFilename()).thenReturn(filename);

    if (isValid) {
      // Create a simple Excel file in memory with the expected "RegisteredPerson"
      // sheet
      Workbook workbook = new XSSFWorkbook();
      Sheet sheet = workbook.createSheet("RegisteredPerson");

      // Create info row (row 0)
      Row infoRow = sheet.createRow(0);
      infoRow.createCell(0).setCellValue("Import Template");

      // Create header row (row 1)
      Row headerRow = sheet.createRow(1);
      headerRow.createCell(0).setCellValue("SeqNo");
      headerRow.createCell(1).setCellValue("FullName");
      headerRow.createCell(2).setCellValue("IdentifierCode");
      headerRow.createCell(3).setCellValue("Role");
      headerRow.createCell(4).setCellValue("Phone");
      headerRow.createCell(5).setCellValue("ControlPointIds");
      headerRow.createCell(6).setCellValue("ControlPointRules");
      headerRow.createCell(7).setCellValue("FaceImageFiles");

      // Create data row (row 2)
      Row dataRow = sheet.createRow(2);
      dataRow.createCell(0).setCellValue("1");
      dataRow.createCell(1).setCellValue("John Doe");
      dataRow.createCell(2).setCellValue("EMP001");
      dataRow.createCell(3).setCellValue("Employee");
      dataRow.createCell(4).setCellValue("1234567890");
      dataRow.createCell(5).setCellValue("1,2,3");
      dataRow.createCell(6).setCellValue("READ,WRITE");
      dataRow.createCell(7).setCellValue("john_face.jpg");

      // Convert to byte array
      java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
      workbook.write(outputStream);
      workbook.close();

      byte[] excelBytes = outputStream.toByteArray();
      when(mockFile.getInputStream()).thenReturn(new ByteArrayInputStream(excelBytes));
    } else {
      // Return invalid data for error testing
      when(mockFile.getInputStream()).thenReturn(new ByteArrayInputStream("invalid excel data".getBytes()));
    }

    return mockFile;
  }

  private MultipartFile createEmptyMockFile() throws IOException {
    MultipartFile mockFile = mock(MultipartFile.class);
    when(mockFile.getOriginalFilename()).thenReturn("empty.xlsx");
    when(mockFile.getInputStream()).thenReturn(null);
    return mockFile;
  }

  @Test
  void processExcelFileAsync_withValidFile_shouldReturnCompletedFuture() throws Exception {
    // Arrange
    MultipartFile validFile = createMockExcelFile("test.xlsx", true);

    // Act
    CompletableFuture<ImportResultDTO> result = excelImportService.processExcelFileAsync(validFile,
        CUSTOMER_PACKAGE_ID);

    // Assert
    assertNotNull(result);
    assertTrue(result.isDone());

    ImportResultDTO importResult = result.get();
    assertNotNull(importResult);
    assertTrue(importResult.isSuccess());
    assertEquals(1, importResult.getTotalRecords());
    assertEquals(1, importResult.getSuccessCount());
    assertEquals(0, importResult.getErrorCount());
  }

  @Test
  void processExcelFileAsync_withInvalidFile_shouldReturnErrorResult() throws Exception {
    // Arrange
    MultipartFile invalidFile = createMockExcelFile("invalid.xlsx", false);

    // Act
    CompletableFuture<ImportResultDTO> result = excelImportService.processExcelFileAsync(invalidFile,
        CUSTOMER_PACKAGE_ID);

    // Assert
    assertNotNull(result);
    assertTrue(result.isDone());

    ImportResultDTO importResult = result.get();
    assertNotNull(importResult);
    assertFalse(importResult.isSuccess());
    assertTrue(importResult.getMessage().contains("Error processing Excel file"));
  }

  @Test
  void processExcelFileAsync_withEmptyFile_shouldReturnErrorResult() throws Exception {
    // Arrange
    MultipartFile emptyFile = createEmptyMockFile();

    // Act
    CompletableFuture<ImportResultDTO> result = excelImportService.processExcelFileAsync(emptyFile,
        CUSTOMER_PACKAGE_ID);

    // Assert
    assertNotNull(result);
    assertTrue(result.isDone());

    ImportResultDTO importResult = result.get();
    assertNotNull(importResult);
    assertFalse(importResult.isSuccess());
  }

  @Test
  void processExcelFileAsync_withNullFile_shouldReturnErrorResult() throws Exception {
    // Act
    CompletableFuture<ImportResultDTO> result = excelImportService.processExcelFileAsync(null, CUSTOMER_PACKAGE_ID);

    // Assert
    assertNotNull(result);
    assertTrue(result.isDone());

    ImportResultDTO importResult = result.get();
    assertNotNull(importResult);
    assertFalse(importResult.isSuccess());
    assertTrue(importResult.getMessage().contains("Error processing Excel file"));
  }

  @Test
  void processExcelFileAsync_withIOException_shouldReturnErrorResult() throws Exception {
    // Arrange
    MultipartFile mockFile = mock(MultipartFile.class);
    when(mockFile.getOriginalFilename()).thenReturn("error.xlsx");
    when(mockFile.getInputStream()).thenThrow(new IOException("File read error"));

    // Act
    CompletableFuture<ImportResultDTO> result = excelImportService.processExcelFileAsync(mockFile, CUSTOMER_PACKAGE_ID);

    // Assert
    assertNotNull(result);
    assertTrue(result.isDone());

    ImportResultDTO importResult = result.get();
    assertNotNull(importResult);
    assertFalse(importResult.isSuccess());
    assertEquals(1, importResult.getErrorCount());
    assertTrue(importResult.getMessage().contains("Error processing Excel file"));
  }

  @Test
  void processExcelFileAsync_withValidParameters_shouldLogCorrectly() throws Exception {
    // Arrange
    MultipartFile validFile = createMockExcelFile("test.xlsx", true);

    // Act
    CompletableFuture<ImportResultDTO> result = excelImportService.processExcelFileAsync(validFile,
        CUSTOMER_PACKAGE_ID);

    // Assert
    assertNotNull(result);
    assertTrue(result.isDone());

    // Verify the file was processed (check result exists)
    ImportResultDTO importResult = result.get();
    assertNotNull(importResult);
    assertTrue(importResult.isSuccess());

    // Verify the filename was used correctly
    verify(validFile, atLeastOnce()).getOriginalFilename();
  }

  @Test
  void processExcelFileAsync_withDifferentCustomerPackageId_shouldProcessCorrectly() throws Exception {
    // Arrange
    Integer differentPackageId = 999;
    MultipartFile validFile = createMockExcelFile("test.xlsx", true);

    // Act
    CompletableFuture<ImportResultDTO> result = excelImportService.processExcelFileAsync(validFile, differentPackageId);

    // Assert
    assertNotNull(result);
    assertTrue(result.isDone());

    ImportResultDTO importResult = result.get();
    assertNotNull(importResult);
    assertTrue(importResult.isSuccess());
    assertEquals(1, importResult.getTotalRecords());
    assertEquals(1, importResult.getSuccessCount());
    assertEquals(0, importResult.getErrorCount());
  }

  @Test
  void processExcelFileAsync_shouldReturnCompletableFuture() throws Exception {
    // Arrange
    MultipartFile validFile = createMockExcelFile("test.xlsx", true);

    // Act
    CompletableFuture<ImportResultDTO> result = excelImportService.processExcelFileAsync(validFile,
        CUSTOMER_PACKAGE_ID);

    // Assert
    assertNotNull(result);
    assertTrue(result instanceof CompletableFuture);

    // Test that we can wait for completion
    ImportResultDTO importResult = result.get(); // This will wait for completion
    assertNotNull(importResult);
    assertTrue(importResult.isSuccess());
  }

  @Test
  void processExcelFileAsync_withLargeFile_shouldHandleCorrectly() throws Exception {
    // Arrange
    MultipartFile mockFile = mock(MultipartFile.class);
    when(mockFile.getOriginalFilename()).thenReturn("large.xlsx");

    // Create larger Excel content with proper structure
    Workbook workbook = new XSSFWorkbook();
    Sheet sheet = workbook.createSheet("RegisteredPerson");

    // Create info row (row 0)
    Row infoRow = sheet.createRow(0);
    infoRow.createCell(0).setCellValue("Large Import Template");

    // Create header row (row 1)
    Row headerRow = sheet.createRow(1);
    headerRow.createCell(0).setCellValue("SeqNo");
    headerRow.createCell(1).setCellValue("FullName");
    headerRow.createCell(2).setCellValue("IdentifierCode");
    headerRow.createCell(3).setCellValue("Role");
    headerRow.createCell(4).setCellValue("Phone");
    headerRow.createCell(5).setCellValue("ControlPointIds");
    headerRow.createCell(6).setCellValue("ControlPointRules");
    headerRow.createCell(7).setCellValue("FaceImageFiles");

    // Create many rows to simulate large file (starting from row 2)
    for (int i = 0; i < 100; i++) {
      Row row = sheet.createRow(i + 2);
      row.createCell(0).setCellValue(String.valueOf(i + 1));
      row.createCell(1).setCellValue("Person " + (i + 1));
      row.createCell(2).setCellValue("EMP" + String.format("%03d", i + 1));
      row.createCell(3).setCellValue("Employee");
      row.createCell(4).setCellValue("123456789" + i);
      row.createCell(5).setCellValue("1,2,3");
      row.createCell(6).setCellValue("READ,WRITE");
      row.createCell(7).setCellValue("person_" + (i + 1) + "_face.jpg");
    }

    java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
    workbook.write(outputStream);
    workbook.close();

    when(mockFile.getInputStream()).thenReturn(new ByteArrayInputStream(outputStream.toByteArray()));

    // Act
    CompletableFuture<ImportResultDTO> result = excelImportService.processExcelFileAsync(mockFile, CUSTOMER_PACKAGE_ID);

    // Assert
    assertNotNull(result);
    assertTrue(result.isDone());

    ImportResultDTO importResult = result.get();
    assertNotNull(importResult);
    assertTrue(importResult.isSuccess());
    assertEquals(100, importResult.getTotalRecords());
    assertEquals(100, importResult.getSuccessCount());
    assertEquals(0, importResult.getErrorCount());
  }
}
