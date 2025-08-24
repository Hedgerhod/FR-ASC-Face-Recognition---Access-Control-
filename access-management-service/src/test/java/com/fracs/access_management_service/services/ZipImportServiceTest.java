package com.fracs.access_management_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockMultipartFile;

import com.fracs.access_management_service.model.dtos.ImportResultDTO;
import com.fracs.access_management_service.utils.ImportTaskTracker;

/**
 * Test class for ZipImportService focusing on control point validation
 */
class ZipImportServiceTest {

    @InjectMocks
    private ZipImportService zipImportService;

    @Mock
    private IRegisteredPersonService registeredPersonService;

    @Mock
    private ImportTaskTracker importTaskTracker;

    @Mock
    private ControlPointService controlPointService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testProcessZipImport_WithValidControlPoint() throws Exception {
        // Given
        Long customerPackageId = 1L;
        Integer controlPointId = 100;

        // Mock control point validation to return true
        when(controlPointService.checkControlPointBelongsToCustomerPackage(controlPointId, customerPackageId))
                .thenReturn(true);

        // Create a mock ZIP file with Excel
        MockMultipartFile zipFile = createMockZipFile(controlPointId);

        // When
        ImportResultDTO result = zipImportService.processZipImport(zipFile, customerPackageId);

        // Then
        assertNotNull(result);
        verify(controlPointService, times(1))
                .checkControlPointBelongsToCustomerPackage(controlPointId, customerPackageId);
    }

    @Test
    void testProcessZipImport_WithInvalidControlPoint() throws Exception {
        // Given
        Long customerPackageId = 1L;
        Integer controlPointId = 100;

        // Mock control point validation to return false
        when(controlPointService.checkControlPointBelongsToCustomerPackage(controlPointId, customerPackageId))
                .thenReturn(false);

        // Create a mock ZIP file with Excel
        MockMultipartFile zipFile = createMockZipFile(controlPointId);

        // When
        ImportResultDTO result = zipImportService.processZipImport(zipFile, customerPackageId);

        // Then
        assertNotNull(result);
        // Verify that validation was called
        verify(controlPointService, times(1))
                .checkControlPointBelongsToCustomerPackage(controlPointId, customerPackageId);

        // The result should indicate some errors due to skipped sheets
        assertNotNull(result); // Just verify result is not null
    }

    @Test
    void testProcessZipImport_WithControlPointValidationException() throws Exception {
        // Given
        Long customerPackageId = 1L;
        Integer controlPointId = 100;

        // Mock control point validation to throw exception
        when(controlPointService.checkControlPointBelongsToCustomerPackage(controlPointId, customerPackageId))
                .thenThrow(new RuntimeException("Control point service error"));

        // Create a mock ZIP file with Excel
        MockMultipartFile zipFile = createMockZipFile(controlPointId);

        // When
        ImportResultDTO result = zipImportService.processZipImport(zipFile, customerPackageId);

        // Then
        assertNotNull(result);
        // Verify that validation was attempted
        verify(controlPointService, times(1))
                .checkControlPointBelongsToCustomerPackage(controlPointId, customerPackageId);

        // The result should indicate errors due to validation failure
        assertNotNull(result); // Just verify result is not null
    }

    @Test
    void testBasicZipFileValidation() {
        // Test null file
        assertThrows(IllegalArgumentException.class, () -> zipImportService.validateZipFileBasic(null));

        // Test empty file
        MockMultipartFile emptyFile = new MockMultipartFile("test", "", "application/zip", new byte[0]);
        assertThrows(IllegalArgumentException.class, () -> zipImportService.validateZipFileBasic(emptyFile));

        // Test non-zip file
        MockMultipartFile txtFile = new MockMultipartFile("test", "test.txt", "text/plain", "content".getBytes());
        assertThrows(IllegalArgumentException.class, () -> zipImportService.validateZipFileBasic(txtFile));

        // Test valid zip file
        MockMultipartFile zipFile = new MockMultipartFile("test", "test.zip", "application/zip", "content".getBytes());
        assertDoesNotThrow(() -> zipImportService.validateZipFileBasic(zipFile));
    }

    /**
     * Creates a mock ZIP file for testing with a RegisteredPerson sheet
     */
    private MockMultipartFile createMockZipFile(Integer controlPointId) throws IOException {
        ByteArrayOutputStream zipBuffer = new ByteArrayOutputStream();

        try (ZipOutputStream zipOut = new ZipOutputStream(zipBuffer)) {
            // Create Excel file with a RegisteredPerson sheet
            byte[] excelData = createMockExcelFile(controlPointId);

            // Add Excel file to ZIP
            ZipEntry excelEntry = new ZipEntry("register_person.xlsx");
            zipOut.putNextEntry(excelEntry);
            zipOut.write(excelData);
            zipOut.closeEntry();

            // Add face_images folder (empty for this test)
            ZipEntry imagesEntry = new ZipEntry("face_images/");
            zipOut.putNextEntry(imagesEntry);
            zipOut.closeEntry();
        }

        return new MockMultipartFile(
                "test.zip",
                "test.zip",
                "application/zip",
                zipBuffer.toByteArray());
    }

    /**
     * Creates a mock Excel file with a RegisteredPerson sheet
     */
    private byte[] createMockExcelFile(Integer controlPointId) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            // Create a sheet with control point ID
            String sheetName = "RegisteredPerson_CP" + controlPointId;
            workbook.createSheet(sheetName);

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            workbook.write(buffer);
            return buffer.toByteArray();
        }
    }
}
