package com.fracs.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import com.fracs.models.dtos.ValidationResult;

@ExtendWith(MockitoExtension.class)
class ExcelServiceTest {

  @InjectMocks
  private ExcelService excelService;

  private MultipartFile validFile;
  private MultipartFile invalidFile;
  private MultipartFile emptyFile;

  @BeforeEach
  void setUp() throws IOException {
    setupTestFiles();
  }

  private void setupTestFiles() throws IOException {
    // Create valid Excel file
    try (Workbook workbook = new XSSFWorkbook()) {
      Sheet sheet = workbook.createSheet("Control Point");

      // Header row
      Row headerRow = sheet.createRow(0);
      headerRow.createCell(0).setCellValue("Name");
      headerRow.createCell(1).setCellValue("Location");
      headerRow.createCell(2).setCellValue("Description");

      // Valid data row
      Row dataRow = sheet.createRow(1);
      dataRow.createCell(0).setCellValue("Main Door");
      dataRow.createCell(1).setCellValue("1st Floor");
      dataRow.createCell(2).setCellValue("Main access point");

      validFile = createMultipartFile(workbook, "valid.xlsx");
    }

    // Create invalid Excel file (missing required name)
    try (Workbook workbook = new XSSFWorkbook()) {
      Sheet sheet = workbook.createSheet("Control Point");

      // Header row
      Row headerRow = sheet.createRow(0);
      headerRow.createCell(0).setCellValue("Name");
      headerRow.createCell(1).setCellValue("Location");
      headerRow.createCell(2).setCellValue("Description");

      // Invalid data row (empty name)
      Row dataRow = sheet.createRow(1);
      dataRow.createCell(0).setCellValue(""); // Empty name
      dataRow.createCell(1).setCellValue("1st Floor");
      dataRow.createCell(2).setCellValue("Description");

      invalidFile = createMultipartFile(workbook, "invalid.xlsx");
    }

    // Create empty Excel file
    try (Workbook workbook = new XSSFWorkbook()) {
      Sheet sheet = workbook.createSheet("Control Point");

      // Only header row
      Row headerRow = sheet.createRow(0);
      headerRow.createCell(0).setCellValue("Name");
      headerRow.createCell(1).setCellValue("Location");
      headerRow.createCell(2).setCellValue("Description");

      emptyFile = createMultipartFile(workbook, "empty.xlsx");
    }
  }

  private MockMultipartFile createMultipartFile(Workbook workbook, String filename) throws IOException {
    java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
    workbook.write(outputStream);
    byte[] content = outputStream.toByteArray();
    return new MockMultipartFile("file", filename,
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", content);
  }

  @Test
  void testGenerateControlPointTemplate_success() throws IOException {
    // When
    ByteArrayInputStream result = excelService.generateControlPointTemplate();

    // Then
    assertNotNull(result);
    assertTrue(result.available() > 0);

    // Verify the Excel file structure
    try (Workbook workbook = WorkbookFactory.create(result)) {
      Sheet sheet = workbook.getSheetAt(0);
      assertEquals("Control Point", sheet.getSheetName());

      // Check header row
      Row headerRow = sheet.getRow(0);
      assertNotNull(headerRow);
      assertEquals("Name", headerRow.getCell(0).getStringCellValue());
      assertEquals("Location", headerRow.getCell(1).getStringCellValue());
      assertEquals("Description", headerRow.getCell(2).getStringCellValue());

      // Check example row
      Row exampleRow = sheet.getRow(1);
      assertNotNull(exampleRow);
      assertEquals("Main Door", exampleRow.getCell(0).getStringCellValue());
      assertEquals("1st Floor", exampleRow.getCell(1).getStringCellValue());
      assertEquals("Main access control point", exampleRow.getCell(2).getStringCellValue());
    }
  }

  @Test
  void testGenerateControlPointTemplate_hasCorrectHeaders() throws IOException {
    // When
    ByteArrayInputStream result = excelService.generateControlPointTemplate();

    // Then
    try (Workbook workbook = WorkbookFactory.create(result)) {
      Sheet sheet = workbook.getSheetAt(0);
      Row headerRow = sheet.getRow(0);

      // Verify all expected headers
      String[] expectedHeaders = { "Name", "Location", "Description" };
      for (int i = 0; i < expectedHeaders.length; i++) {
        assertEquals(expectedHeaders[i], headerRow.getCell(i).getStringCellValue());
      }
    }
  }

  @Test
  void testGenerateControlPointTemplate_hasComments() throws IOException {
    // When
    ByteArrayInputStream result = excelService.generateControlPointTemplate();

    // Then
    try (Workbook workbook = WorkbookFactory.create(result)) {
      Sheet sheet = workbook.getSheetAt(0);
      Row headerRow = sheet.getRow(0);

      // Check that headers have comments
      for (int i = 0; i < 3; i++) {
        Cell cell = headerRow.getCell(i);
        assertNotNull(cell.getCellComment(), "Header cell " + i + " should have a comment");
      }
    }
  }

  @Test
  void testValidateExcelFile_validFile_success() throws IOException {
    // Given
    Long customerPackageId = 1L;

    // When
    ValidationResult result = excelService.validateExcelFile(validFile, customerPackageId);

    // Then
    assertTrue(result.isValid());
    assertEquals(1, result.getValidControlPoints().size());
    assertEquals("Main Door", result.getValidControlPoints().get(0).getName());
    assertEquals("1st Floor", result.getValidControlPoints().get(0).getLocation());
    assertEquals("Main access point", result.getValidControlPoints().get(0).getDescription());
    assertEquals(customerPackageId, result.getValidControlPoints().get(0).getCustomerPackageID());
    assertEquals(0, result.getErrorCount());
    assertNull(result.getErrorFile());
  }

  @Test
  void testValidateExcelFile_invalidFile_returnsErrors() throws IOException {
    // Given
    Long customerPackageId = 1L;

    // When
    ValidationResult result = excelService.validateExcelFile(invalidFile, customerPackageId);

    // Then
    assertFalse(result.isValid());
    assertTrue(result.getValidControlPoints().isEmpty());
    assertTrue(result.getErrorCount() > 0);
    assertNotNull(result.getErrorFile());
  }

  @Test
  void testValidateExcelFile_emptyFile_success() throws IOException {
    // Given
    Long customerPackageId = 1L;

    // When
    ValidationResult result = excelService.validateExcelFile(emptyFile, customerPackageId);

    // Then
    assertTrue(result.isValid());
    assertTrue(result.getValidControlPoints().isEmpty());
    assertEquals(0, result.getErrorCount());
    assertNull(result.getErrorFile());
  }

  @Test
  void testValidateExcelFile_nullCustomerPackageId() throws IOException {
    // When
    ValidationResult result = excelService.validateExcelFile(validFile, null);

    // Then
    assertTrue(result.isValid());
    assertEquals(1, result.getValidControlPoints().size());
    assertNull(result.getValidControlPoints().get(0).getCustomerPackageID());
  }

  @Test
  void testValidateExcelFile_multipleValidRows() throws IOException {
    // Given
    MultipartFile multiRowFile = createMultiRowFile();
    Long customerPackageId = 1L;

    // When
    ValidationResult result = excelService.validateExcelFile(multiRowFile, customerPackageId);

    // Then
    assertTrue(result.isValid());
    assertEquals(2, result.getValidControlPoints().size());
    assertEquals("Control Point 1", result.getValidControlPoints().get(0).getName());
    assertEquals("Control Point 2", result.getValidControlPoints().get(1).getName());
  }

  @Test
  void testValidateExcelFile_mixedValidInvalidRows() throws IOException {
    // Given
    MultipartFile mixedFile = createMixedFile();
    Long customerPackageId = 1L;

    // When
    ValidationResult result = excelService.validateExcelFile(mixedFile, customerPackageId);

    // Then
    assertFalse(result.isValid());
    assertTrue(result.getErrorCount() > 0);
    assertNotNull(result.getErrorFile());
  }

  @Test
  void testValidateExcelFile_withNullValues() throws IOException {
    // Given
    MultipartFile nullValueFile = createFileWithNullValues();
    Long customerPackageId = 1L;

    // When
    ValidationResult result = excelService.validateExcelFile(nullValueFile, customerPackageId);

    // Then
    assertTrue(result.isValid());
    assertEquals(1, result.getValidControlPoints().size());
    assertEquals("Valid Name", result.getValidControlPoints().get(0).getName());
    assertNull(result.getValidControlPoints().get(0).getLocation());
    assertNull(result.getValidControlPoints().get(0).getDescription());
  }

  @Test
  void testValidateExcelFile_withNumericValues() throws IOException {
    // Given
    MultipartFile numericFile = createFileWithNumericValues();
    Long customerPackageId = 1L;

    // When
    ValidationResult result = excelService.validateExcelFile(numericFile, customerPackageId);

    // Then
    assertTrue(result.isValid());
    assertEquals(1, result.getValidControlPoints().size());
    assertEquals("123", result.getValidControlPoints().get(0).getName());
  }

  @Test
  void testValidateExcelFile_ioException() {
    // Given
    MultipartFile corruptedFile = mock(MultipartFile.class);
    try {
      when(corruptedFile.getInputStream()).thenThrow(new IOException("File corrupted"));
    } catch (IOException e) {
      // Expected for setup
    }

    // When & Then
    assertThrows(IOException.class, () -> {
      excelService.validateExcelFile(corruptedFile, 1L);
    });
  }

  @Test
  void testValidateExcelFile_emptyRowsSkipped() throws IOException {
    // Given
    MultipartFile fileWithEmptyRows = createFileWithEmptyRows();
    Long customerPackageId = 1L;

    // When
    ValidationResult result = excelService.validateExcelFile(fileWithEmptyRows, customerPackageId);

    // Then
    assertTrue(result.isValid());
    assertEquals(1, result.getValidControlPoints().size());
    assertEquals("Valid Control Point", result.getValidControlPoints().get(0).getName());
  }

  // Helper methods for creating test files

  private MultipartFile createMultiRowFile() throws IOException {
    try (Workbook workbook = new XSSFWorkbook()) {
      Sheet sheet = workbook.createSheet("Control Point");

      // Header row
      Row headerRow = sheet.createRow(0);
      headerRow.createCell(0).setCellValue("Name");
      headerRow.createCell(1).setCellValue("Location");
      headerRow.createCell(2).setCellValue("Description");

      // Valid data rows
      Row dataRow1 = sheet.createRow(1);
      dataRow1.createCell(0).setCellValue("Control Point 1");
      dataRow1.createCell(1).setCellValue("Location 1");
      dataRow1.createCell(2).setCellValue("Description 1");

      Row dataRow2 = sheet.createRow(2);
      dataRow2.createCell(0).setCellValue("Control Point 2");
      dataRow2.createCell(1).setCellValue("Location 2");
      dataRow2.createCell(2).setCellValue("Description 2");

      return createMultipartFile(workbook, "multirow.xlsx");
    }
  }

  private MultipartFile createMixedFile() throws IOException {
    try (Workbook workbook = new XSSFWorkbook()) {
      Sheet sheet = workbook.createSheet("Control Point");

      // Header row
      Row headerRow = sheet.createRow(0);
      headerRow.createCell(0).setCellValue("Name");
      headerRow.createCell(1).setCellValue("Location");
      headerRow.createCell(2).setCellValue("Description");

      // Valid row
      Row validRow = sheet.createRow(1);
      validRow.createCell(0).setCellValue("Valid Control Point");
      validRow.createCell(1).setCellValue("Valid Location");
      validRow.createCell(2).setCellValue("Valid Description");

      // Invalid row (empty name)
      Row invalidRow = sheet.createRow(2);
      invalidRow.createCell(0).setCellValue("");
      invalidRow.createCell(1).setCellValue("Invalid Location");
      invalidRow.createCell(2).setCellValue("Invalid Description");

      return createMultipartFile(workbook, "mixed.xlsx");
    }
  }

  private MultipartFile createFileWithNullValues() throws IOException {
    try (Workbook workbook = new XSSFWorkbook()) {
      Sheet sheet = workbook.createSheet("Control Point");

      // Header row
      Row headerRow = sheet.createRow(0);
      headerRow.createCell(0).setCellValue("Name");
      headerRow.createCell(1).setCellValue("Location");
      headerRow.createCell(2).setCellValue("Description");

      // Row with null location and description
      Row dataRow = sheet.createRow(1);
      dataRow.createCell(0).setCellValue("Valid Name");
      // cells 1 and 2 are null

      return createMultipartFile(workbook, "nullvalues.xlsx");
    }
  }

  private MultipartFile createFileWithNumericValues() throws IOException {
    try (Workbook workbook = new XSSFWorkbook()) {
      Sheet sheet = workbook.createSheet("Control Point");

      // Header row
      Row headerRow = sheet.createRow(0);
      headerRow.createCell(0).setCellValue("Name");
      headerRow.createCell(1).setCellValue("Location");
      headerRow.createCell(2).setCellValue("Description");

      // Row with numeric name
      Row dataRow = sheet.createRow(1);
      dataRow.createCell(0).setCellValue(123);
      dataRow.createCell(1).setCellValue("Location");
      dataRow.createCell(2).setCellValue("Description");

      return createMultipartFile(workbook, "numeric.xlsx");
    }
  }

  private MultipartFile createFileWithEmptyRows() throws IOException {
    try (Workbook workbook = new XSSFWorkbook()) {
      Sheet sheet = workbook.createSheet("Control Point");

      // Header row
      Row headerRow = sheet.createRow(0);
      headerRow.createCell(0).setCellValue("Name");
      headerRow.createCell(1).setCellValue("Location");
      headerRow.createCell(2).setCellValue("Description");

      // Empty row
      sheet.createRow(1);

      // Valid row
      Row validRow = sheet.createRow(2);
      validRow.createCell(0).setCellValue("Valid Control Point");
      validRow.createCell(1).setCellValue("Valid Location");
      validRow.createCell(2).setCellValue("Valid Description");

      // Another empty row
      sheet.createRow(3);

      return createMultipartFile(workbook, "emptyrows.xlsx");
    }
  }
}
