package com.fracs.access_management_service.services;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fracs.access_management_service.model.dtos.ImportResultDTO;

import lombok.extern.slf4j.Slf4j;

/**
 * Service for processing Excel import operations asynchronously
 */
@Service
@Slf4j
public class ExcelImportService {

    /**
     * Process Excel file asynchronously
     * 
     * @param file              The Excel file to process
     * @param customerPackageId The customer package ID
     * @return CompletableFuture with import results
     */
    @Async
    public CompletableFuture<ImportResultDTO> processExcelFileAsync(MultipartFile file, Integer customerPackageId) {
        if (file == null) {
            log.error("Excel file is null");
            ImportResultDTO errorResult = ImportResultDTO.builder()
                    .success(false)
                    .message("Error processing Excel file: File is null")
                    .errorCount(1)
                    .errors(List.of("File is null"))
                    .build();
            return CompletableFuture.completedFuture(errorResult);
        }

        log.info("Starting async processing of Excel file: {} for customer package: {}",
                file.getOriginalFilename(), customerPackageId);

        try {
            ImportResultDTO result = processExcelFile(file, customerPackageId);
            log.info("Completed processing Excel file: {} with result: {}",
                    file.getOriginalFilename(), result.isSuccess() ? "SUCCESS" : "FAILED");
            return CompletableFuture.completedFuture(result);
        } catch (Exception e) {
            log.error("Error processing Excel file: {}", file.getOriginalFilename(), e);
            ImportResultDTO errorResult = ImportResultDTO.builder()
                    .success(false)
                    .message("Error processing Excel file: " + e.getMessage())
                    .errorCount(1)
                    .errors(List.of(e.getMessage()))
                    .build();
            return CompletableFuture.completedFuture(errorResult);
        }
    }

    /**
     * Process Excel file synchronously
     * 
     * @param file              The Excel file to process
     * @param customerPackageId The customer package ID
     * @return ImportResultDTO with processing results
     * @throws IOException if file processing fails
     */
    public ImportResultDTO processExcelFile(MultipartFile file, Integer customerPackageId) throws IOException {
        log.info("Processing Excel file: {} for customer package: {}",
                file.getOriginalFilename(), customerPackageId);

        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        int totalRecords = 0;
        int successCount = 0;
        int errorCount = 0;

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            // Process RegisteredPerson sheet
            Sheet sheet = workbook.getSheet("RegisteredPerson");
            if (sheet == null) {
                throw new IllegalArgumentException("RegisteredPerson sheet not found in the Excel file");
            }

            // Skip header rows (row 0 is info, row 1 is header, start from row 2)
            for (int rowIndex = 2; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null || isRowEmpty(row)) {
                    continue;
                }

                totalRecords++;
                try {
                    processPersonRow(row, customerPackageId);
                    successCount++;
                } catch (Exception e) {
                    errorCount++;
                    String error = String.format("Row %d: %s", rowIndex + 1, e.getMessage());
                    errors.add(error);
                    log.warn("Error processing row {}: {}", rowIndex + 1, e.getMessage());
                }
            }

            String message = String.format("Processed %d records: %d successful, %d failed",
                    totalRecords, successCount, errorCount);

            return ImportResultDTO.builder()
                    .success(errorCount == 0)
                    .message(message)
                    .totalRecords(totalRecords)
                    .successCount(successCount)
                    .errorCount(errorCount)
                    .errors(errors)
                    .warnings(warnings)
                    .build();

        } catch (Exception e) {
            log.error("Error processing Excel file: {}", file.getOriginalFilename(), e);
            throw new IOException("Failed to process Excel file: " + e.getMessage(), e);
        }
    }

    /**
     * Process a single person row from the Excel sheet
     * 
     * @param row               The Excel row to process
     * @param customerPackageId The customer package ID
     * @throws Exception if processing fails
     */
    private void processPersonRow(Row row, Integer customerPackageId) throws Exception {
        // Extract data from row cells
        String seqNo = getCellValueAsString(row.getCell(0));
        String fullName = getCellValueAsString(row.getCell(1));
        String identifierCode = getCellValueAsString(row.getCell(2));
        String role = getCellValueAsString(row.getCell(3));
        String phone = getCellValueAsString(row.getCell(4));
        String controlPointIds = getCellValueAsString(row.getCell(5));
        String controlPointRules = getCellValueAsString(row.getCell(6));
        String faceImageFiles = getCellValueAsString(row.getCell(7));

        // Validate required fields
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("FullName is required");
        }
        if (identifierCode == null || identifierCode.trim().isEmpty()) {
            throw new IllegalArgumentException("IdentifierCode is required");
        }
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Role is required");
        }

        // Skip rows that are marked as exceeding limits
        if ("Exceeds limit".equals(seqNo)) {
            log.info("Skipping row marked as exceeding package limit");
            return;
        }

        // TODO: Implement actual person creation/update logic here
        // This is where you would call your existing services to create
        // RegisteredPerson entities
        log.info("Processing person: {} - {} ({})", seqNo, fullName, identifierCode);

        // For now, just log the processing - you can implement the actual business
        // logic here
        log.debug("Person details: Name={}, Code={}, Role={}, Phone={}, CP IDs={}, CP Rules={}, Images={}",
                fullName, identifierCode, role, phone, controlPointIds, controlPointRules, faceImageFiles);
    }

    /**
     * Check if a row is empty
     * 
     * @param row The row to check
     * @return true if the row is empty, false otherwise
     */
    private boolean isRowEmpty(Row row) {
        if (row == null)
            return true;

        for (int cellIndex = 0; cellIndex < 8; cellIndex++) {
            Cell cell = row.getCell(cellIndex);
            if (cell != null && !getCellValueAsString(cell).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Get cell value as string
     * 
     * @param cell The cell to get value from
     * @return String value of the cell
     */
    private String getCellValueAsString(Cell cell) {
        if (cell == null)
            return "";

        switch (cell.getCellType()) {
            case NUMERIC:
                return String.valueOf((int) cell.getNumericCellValue());
            case STRING:
                return cell.getStringCellValue().trim();
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue().trim();
                } catch (Exception e) {
                    return String.valueOf(cell.getNumericCellValue());
                }
            default:
                return cell.toString().trim();
        }
    }
}
