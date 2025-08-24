package com.fracs.access_management_service.services;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.lang.NonNull;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fracs.access_management_service.model.dtos.ImportResultDTO;
import com.fracs.access_management_service.model.requests.RegisteredPersonExcelData;
import com.fracs.access_management_service.utils.ImportTaskTracker;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.NotificationMessage;
import vn.edu.fpt.model.requests.RegisteredPersonRequest;

/**
 * Service for processing ZIP import operations containing Excel file and face
 * images
 */
@Service
@Slf4j
public class ZipImportService {

    @Autowired
    @Qualifier("resilientRegisteredPersonService")
    private IRegisteredPersonService registeredPersonService;

    @Autowired
    private ImportTaskTracker importTaskTracker;

    @Autowired
    private ControlPointService controlPointService;

    @Autowired
    private ICustomerPackageService customerPackageService;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * Validates and processes a ZIP file containing register_person.xlsx and
     * face_images folder
     * 
     * @param zipFile           The ZIP file to process
     * @param customerPackageId The customer package ID
     * @return ImportResultDTO with processing results
     * @throws IOException              if file processing fails
     * @throws IllegalArgumentException if ZIP structure is invalid
     */
    public ImportResultDTO processZipImport(MultipartFile zipFile, Long customerPackageId)
            throws IOException, IllegalArgumentException {

        log.info("Starting ZIP import processing for file: {}", zipFile.getOriginalFilename());

        // Validate file type
        validateZipFile(zipFile);

        // Extract ZIP contents
        ZipContents zipContents = extractZipContents(zipFile);

        // Validate ZIP structure
        validateZipStructure(zipContents);

        // Process Excel file and create registered persons directly
        return processExcelWithImages(zipContents, customerPackageId);
    }

    /**
     * Asynchronously processes a ZIP file containing register_person.xlsx and face
     * images
     * 
     * @param zipFile           The ZIP file to process
     * @param customerPackageId The customer package ID
     * @return CompletableFuture containing ImportResultDTO with processing results
     */
    @Async
    public CompletableFuture<ImportResultDTO> processZipImportAsync(MultipartFile zipFile, Long customerPackageId) {
        return processZipImportAsyncWithJobId(zipFile, customerPackageId, null);
    }

    /**
     * Asynchronously processes a ZIP file with job ID for progress tracking
     * 
     * @param zipFile           The ZIP file to process
     * @param customerPackageId The customer package ID
     * @param jobId             The job ID for progress tracking
     * @return CompletableFuture containing ImportResultDTO with processing results
     */
    @Async
    public CompletableFuture<ImportResultDTO> processZipImportAsyncWithJobId(MultipartFile zipFile,
            Long customerPackageId, String jobId) {
        log.info("Starting async ZIP import processing for file: {} with job ID: {}", zipFile.getOriginalFilename(),
                jobId);

        try {
            // Update progress: Starting validation
            if (jobId != null) {
                importTaskTracker.updateJobProgress(jobId, 0, 100, "Validating ZIP file");
            }

            // Process the ZIP file
            ImportResultDTO result = processZipImportWithProgress(zipFile, customerPackageId, jobId);

            // Update progress: Completed
            if (jobId != null) {
                importTaskTracker.updateJobProgress(jobId, 100, 100, "Processing completed");
                // Set job status based on result success
                if (result.isSuccess() && result.getErrorCount() == 0) {
                    importTaskTracker.updateJobStatus(jobId, "COMPLETED");
                } else {
                    importTaskTracker.updateJobStatus(jobId, "FAILED");
                }
            }

            log.info("Async ZIP import completed - Success: {}, Errors: {}",
                    result.getSuccessCount(), result.getErrorCount());
            return CompletableFuture.completedFuture(result);

        } catch (IllegalArgumentException e) {
            log.error("Validation error during async ZIP processing: {}", e.getMessage());
            if (jobId != null) {
                importTaskTracker.updateJobProgress(jobId, 0, 100, "Validation failed: " + e.getMessage());
                importTaskTracker.updateJobStatusWithError(jobId, "FAILED", e.getMessage());
            }
            ImportResultDTO result = ImportResultDTO.builder()
                    .success(false)
                    .message("Validation error: " + e.getMessage())
                    .successCount(0)
                    .errorCount(1)
                    .build();
            return CompletableFuture.completedFuture(result);

        } catch (IOException e) {
            log.error("IO error during async ZIP processing", e);
            if (jobId != null) {
                importTaskTracker.updateJobProgress(jobId, 0, 100, "IO error: " + e.getMessage());
                importTaskTracker.updateJobStatusWithError(jobId, "FAILED", "IO error: " + e.getMessage());
            }
            ImportResultDTO result = ImportResultDTO.builder()
                    .success(false)
                    .message("Error reading ZIP file: " + e.getMessage())
                    .successCount(0)
                    .errorCount(1)
                    .build();
            return CompletableFuture.completedFuture(result);

        } catch (Exception e) {
            log.error("Unexpected error during async ZIP processing", e);
            if (jobId != null) {
                importTaskTracker.updateJobProgress(jobId, 0, 100, "Processing error: " + e.getMessage());
                importTaskTracker.updateJobStatusWithError(jobId, "FAILED", "Processing error: " + e.getMessage());
            }
            ImportResultDTO result = ImportResultDTO.builder()
                    .success(false)
                    .message("Error processing ZIP file: " + e.getMessage())
                    .successCount(0)
                    .errorCount(1)
                    .build();
            return CompletableFuture.completedFuture(result);
        }
    }

    /**
     * Basic validation for ZIP file upload (fast validation only)
     * Only checks file format and basic properties without extracting contents
     */
    public void validateZipFileBasic(MultipartFile file) throws IllegalArgumentException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be null or empty");
        }

        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new IllegalArgumentException("Filename cannot be null");
        }

        String lowerFilename = filename.toLowerCase();
        if (!lowerFilename.endsWith(".zip") && !lowerFilename.endsWith(".rar")) {
            throw new IllegalArgumentException("File must be in ZIP or RAR format");
        }

        // Check file size limits (optional - add reasonable limits)
        long maxSize = 100 * 1024 * 1024; // 100MB limit
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("File size exceeds limit of " + (maxSize / 1024 / 1024) + "MB");
        }

        log.info("Basic ZIP file validation passed for: {} (size: {} bytes)", filename, file.getSize());
    }

    /**
     * Validates that the uploaded file is a valid ZIP or RAR file
     */
    private void validateZipFile(MultipartFile file) throws IllegalArgumentException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be null or empty");
        }

        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new IllegalArgumentException("Filename cannot be null");
        }

        String lowerFilename = filename.toLowerCase();
        if (!lowerFilename.endsWith(".zip") && !lowerFilename.endsWith(".rar")) {
            throw new IllegalArgumentException("File must be in ZIP or RAR format");
        }

        log.info("ZIP file validation passed for: {}", filename);
    }

    /**
     * Processes ZIP import with progress tracking
     */
    private ImportResultDTO processZipImportWithProgress(MultipartFile zipFile, Long customerPackageId, String jobId)
            throws IOException, IllegalArgumentException {

        log.info("Starting ZIP import processing with progress tracking for file: {}", zipFile.getOriginalFilename());

        // Update progress: File validation (1%)
        if (jobId != null) {
            importTaskTracker.updateJobProgress(jobId, 1, 100, "Validating file format");
        }

        // Validate file type
        validateZipFile(zipFile);

        // Update progress: Extracting ZIP contents (2%)
        if (jobId != null) {
            importTaskTracker.updateJobProgress(jobId, 2, 100, "Extracting ZIP contents");
        }

        // Extract ZIP contents
        ZipContents zipContents = extractZipContents(zipFile);

        // Update progress: Validating ZIP structure (3%)
        if (jobId != null) {
            importTaskTracker.updateJobProgress(jobId, 3, 100, "Validating ZIP structure");
        }

        // Validate ZIP structure
        validateZipStructure(zipContents);

        // Update progress: Processing Excel file (4%)
        if (jobId != null) {
            importTaskTracker.updateJobProgress(jobId, 4, 100, "Processing Excel file");
        }

        // Process Excel file and create registered persons with progress tracking
        return processExcelWithImagesAndProgress(zipContents, customerPackageId, jobId);
    }

    /**
     * Extracts contents from ZIP file
     */
    private ZipContents extractZipContents(MultipartFile zipFile) throws IOException {
        ZipContents contents = new ZipContents();

        try (ZipInputStream zipInputStream = new ZipInputStream(zipFile.getInputStream())) {
            ZipEntry entry;

            while ((entry = zipInputStream.getNextEntry()) != null) {
                String entryName = entry.getName();
                log.debug("Processing ZIP entry: {}", entryName);

                if (entry.isDirectory()) {
                    continue;
                }

                byte[] entryData = readAllBytes(zipInputStream);

                if (entryName.equals("register_person.xlsx")) {
                    contents.excelFile = new InMemoryMultipartFile(
                            "register_person.xlsx",
                            "register_person.xlsx",
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                            entryData);
                    log.info("Found Excel file: {}", entryName);
                } else if (entryName.startsWith("face_images/") && !entryName.equals("face_images/")) {
                    String imageFileName = entryName.substring("face_images/".length());
                    InMemoryMultipartFile imageFile = new InMemoryMultipartFile(
                            imageFileName,
                            imageFileName,
                            getImageContentType(imageFileName),
                            entryData);
                    contents.imageFiles.put(imageFileName, imageFile);
                    log.debug("Found image file: {}", imageFileName);
                }
                zipInputStream.closeEntry();
            }
        }

        return contents;
    }

    /**
     * Reads all bytes from InputStream
     */
    private byte[] readAllBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[1024];
        int bytesRead;

        while ((bytesRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, bytesRead);
        }

        return buffer.toByteArray();
    }

    /**
     * Validates that ZIP contains required structure
     */
    private void validateZipStructure(ZipContents contents) throws IllegalArgumentException {
        if (contents.getExcelFile() == null) {
            throw new IllegalArgumentException("ZIP file must contain 'register_person.xlsx' file");
        }

        if (contents.getImageFiles().isEmpty()) {
            log.warn("No face images found in ZIP file - this may be valid if no face images are required");
        }

        log.info("ZIP structure validation passed. Found {} image files", contents.getImageFiles().size());
    }

    /**
     * Processes Excel file with multiple sheets and maps face images to create
     * registered persons with progress tracking
     * Each sheet represents persons for one control point
     * Converts each data row to RegisteredPersonExcelData
     */
    private ImportResultDTO processExcelWithImagesAndProgress(ZipContents contents, Long customerPackageId,
            String jobId)
            throws IOException {

        int successCount = 0;
        int errorCount = 0;
        List<String> errors = new ArrayList<>();
        List<RegisteredPersonExcelData> allPersonsData = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(contents.getExcelFile().getInputStream())) {

            log.info("Processing Excel workbook with {} sheets", workbook.getNumberOfSheets());

            // Update progress: Analyzing Excel structure (5%)
            if (jobId != null) {
                importTaskTracker.updateJobProgress(jobId, 5, 100, "Analyzing Excel structure");
            }

            // First pass: Count total records to provide accurate progress
            int totalRecordsToProcess = 0;
            for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
                Sheet sheet = workbook.getSheetAt(sheetIndex);
                String sheetName = sheet.getSheetName();

                if (sheetName.startsWith("RegisteredPerson")) {
                    int recordsInSheet = Math.max(0, sheet.getLastRowNum() - 1); // Exclude header rows
                    totalRecordsToProcess += recordsInSheet;
                }
            }

            log.info("Total records to process: {}", totalRecordsToProcess);

            // Initialize progress tracking with accurate total
            if (jobId != null) {
                importTaskTracker.initializeJobProgress(jobId, totalRecordsToProcess, "Starting data processing");
                importTaskTracker.updateJobProgress(jobId, 7, 100,
                        "Validating control points and processing Excel sheets");
            }

            // Process all sheets except ControlPoints sheet
            for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
                Sheet sheet = workbook.getSheetAt(sheetIndex);
                String sheetName = sheet.getSheetName();

                // Skip ControlPoints sheet, only process RegisteredPerson sheets
                if ("ControlPoints".equals(sheetName)) {
                    log.info("Skipping ControlPoints sheet");
                    continue;
                }

                // Process RegisteredPerson sheets (should start with "RegisteredPerson")
                if (sheetName.startsWith("RegisteredPerson")) {
                    log.info("Processing sheet: {} with {} rows", sheetName, sheet.getLastRowNum() + 1);

                    // Extract control point ID from sheet name
                    Integer controlPointId = extractControlPointIdFromSheetName(sheetName);

                    // Validate that the control point belongs to the customer package
                    if (controlPointId != null) {
                        try {
                            boolean belongsToPackage = controlPointService.checkControlPointBelongsToCustomerPackage(
                                    controlPointId, customerPackageId);

                            if (!belongsToPackage) {
                                String error = String.format(
                                        "Control Point ID %d in sheet '%s' does not belong to Customer Package ID %d. Skipping sheet.",
                                        controlPointId, sheetName, customerPackageId);
                                errors.add(error);
                                log.error(error);

                                // Skip processing this sheet
                                continue;
                            }

                            log.info("Validated: Control Point ID {} belongs to Customer Package ID {}",
                                    controlPointId, customerPackageId);

                        } catch (Exception e) {
                            String error = String.format(
                                    "Error validating Control Point ID %d for sheet '%s': %s. Skipping sheet.",
                                    controlPointId, sheetName, e.getMessage());
                            errors.add(error);
                            log.error(error);

                            // Skip processing this sheet
                            continue;
                        }
                    } else {
                        log.warn(
                                "Could not extract Control Point ID from sheet name: {}. Processing without validation.",
                                sheetName);
                    }

                    // Update progress: Processing specific sheet (7-10%)
                    if (jobId != null) {
                        int sheetProgress = 7 + (sheetIndex * 3) / workbook.getNumberOfSheets();
                        importTaskTracker.updateJobProgress(jobId, sheetProgress, 100,
                                "Validated and processing sheet: " + sheetName);
                    }

                    // Process persons in this sheet
                    List<RegisteredPersonExcelData> sheetPersons = processRegisteredPersonSheet(
                            sheet, sheetName, controlPointId, customerPackageId, contents, errors);

                    allPersonsData.addAll(sheetPersons);
                    log.info("Processed {} persons from sheet: {}", sheetPersons.size(), sheetName);
                }
            }

            // Update progress: Starting person creation (10%)
            if (jobId != null) {
                importTaskTracker.updateJobProgress(jobId, 10, 100, "Starting registered person creation");
            }

            // Create registered persons from all collected data with detailed progress
            for (int i = 0; i < allPersonsData.size(); i++) {
                RegisteredPersonExcelData personData = allPersonsData.get(i);
                try {
                    // Basic validation
                    if (personData.getFullName() == null || personData.getFullName().trim().isEmpty() ||
                            personData.getIdentifierCode() == null || personData.getIdentifierCode().trim().isEmpty() ||
                            personData.getRole() == null || personData.getRole().trim().isEmpty()) {
                        errorCount++;
                        errors.add(String.format("Missing required fields (FullName, IdentifierCode, or Role)"));
                        continue;
                    }

                    // Process synchronously to get accurate success/error counts
                    registeredPersonService.createRegisteredPersonFromExcel(personData, customerPackageId);
                    successCount++;

                    // Update progress with dynamic interval for better real-time experience
                    // Person creation takes 10% to 95% (85% total)
                    int updateInterval = allPersonsData.size() <= 20 ? 1 : (allPersonsData.size() <= 100 ? 2 : 3);

                    if (jobId != null && (i % updateInterval == 0 || i == allPersonsData.size() - 1)) {
                        int personProgress = 10 + ((i + 1) * 85) / allPersonsData.size();
                        String progressMessage = String.format("Created %d/%d persons (Latest: %s)",
                                successCount, allPersonsData.size(), personData.getFullName());

                        importTaskTracker.updateJobProgress(jobId, personProgress, 100, progressMessage);

                        log.info("Person creation progress: {}% - {}", personProgress, progressMessage);
                    }

                    log.debug("Successfully created person: {}", personData.getFullName());
                } catch (Exception e) {
                    errorCount++;
                    String error = String.format("Error creating person %s: %s",
                            personData.getFullName(), e.getMessage());
                    errors.add(error);
                    log.error(error);

                    // Update progress even for errors - use same interval logic as success case
                    int updateInterval = allPersonsData.size() <= 20 ? 1 : (allPersonsData.size() <= 100 ? 2 : 3);

                    if (jobId != null && (i % updateInterval == 0 || i == allPersonsData.size() - 1)) {
                        int personProgress = 10 + ((i + 1) * 85) / allPersonsData.size();
                        String progressMessage = String.format(
                                "Processed %d/%d persons (%d success, %d errors, Latest: %s)",
                                i + 1, allPersonsData.size(), successCount, errorCount, personData.getFullName());
                        importTaskTracker.updateJobProgress(jobId, personProgress, 100, progressMessage);

                        log.warn("Person creation progress with errors: {}% - {}", personProgress, progressMessage);
                    }
                }
            }
        }

        log.info("Successfully processed {} person records from Excel, {} errors", successCount, errorCount);

        // Final progress update (95% -> 100%)
        if (jobId != null) {
            importTaskTracker.updateJobProgress(jobId, 98, 100, "Finalizing import results");
            importTaskTracker.updateJobProgress(jobId, 100, 100, "Import completed");
        }

        try {
            NotificationMessage msg = new NotificationMessage();
            msg.setNotificationType("SYSTEM");
            msg.setTitle("You have successfully import as employees.");
            msg.setContent(String.format("Congratulations! Processed %d records successfully, %d errors", successCount,
                    errorCount));

            // Get user ID and convert to List if present
            Optional<UUID> userIdOpt = customerPackageService
                    .findUserIdByCustomerPackageId(customerPackageId.intValue());
            if (userIdOpt.isPresent()) {
                msg.setRecipientIds(List.of(userIdOpt.get()));
                rabbitTemplate.convertAndSend("notification-queue", msg);
            } else {
                log.warn("Cannot send notification: User ID not found for customer package ID: {}", customerPackageId);
            }
        } catch (Exception ex) {
            System.err.println("Failed to send notification: " + ex.getMessage());
        }

        // Return result summary
        ImportResultDTO result = ImportResultDTO.builder()
                .success(errorCount == 0)
                .message(String.format("Processed %d records successfully, %d errors", successCount, errorCount))
                .successCount(successCount)
                .errorCount(errorCount)
                .build();

        return result;
    }

    /**
     * Processes with multiple sheets and maps face images to create
     * registered persons
     * Each sheet represents persons for one control point
     * Converts each data row to RegisteredPersonExcelData
     */
    private ImportResultDTO processExcelWithImages(ZipContents contents, Long customerPackageId)
            throws IOException {
        // Use the progress version with null jobId for backward compatibility
        return processExcelWithImagesAndProgress(contents, customerPackageId, null);
    }

    /**
     * Processes a single RegisteredPerson sheet and converts rows to
     * RegisteredPersonExcelData
     */
    private List<RegisteredPersonExcelData> processRegisteredPersonSheet(Sheet sheet, String sheetName,
            Integer controlPointId, Long customerPackageId, ZipContents contents, List<String> errors) {

        List<RegisteredPersonExcelData> personsData = new ArrayList<>();

        // Skip header rows (row 0 is info, row 1 is header, start from row 2)
        for (int rowIndex = 2; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null || isRowEmpty(row)) {
                continue;
            }

            try {
                RegisteredPersonExcelData personData = convertRowToRegisteredPersonExcelData(
                        row, rowIndex, sheetName, controlPointId, customerPackageId, contents);

                if (personData != null) {
                    personsData.add(personData);
                }
            } catch (Exception e) {
                String error = String.format("Error processing sheet %s, row %d: %s", sheetName, rowIndex + 1,
                        e.getMessage());
                errors.add(error);
                log.error(error);
            }
        }

        return personsData;
    }

    /**
     * Converts Excel row to RegisteredPersonExcelData based on new template
     * structure:
     * No., FullName, IdentifierCode, Role, Phone, FaceImageFiles, Start Date, End
     * Date, Start Time, End Time, Days of Week
     */
    private RegisteredPersonExcelData convertRowToRegisteredPersonExcelData(Row row, int rowIndex,
            String sheetName, Integer controlPointId, Long customerPackageId, ZipContents contents) throws Exception {

        // Extract data from Excel columns based on new template structure
        String seqNo = getCellValueAsString(row.getCell(0)); // No.
        String fullName = getCellValueAsString(row.getCell(1)); // FullName
        String identifierCode = getCellValueAsString(row.getCell(2)); // IdentifierCode
        String role = getCellValueAsString(row.getCell(3)); // Role
        String phone = getCellValueAsString(row.getCell(4)); // Phone
        String faceImageFiles = getCellValueAsString(row.getCell(5)); // FaceImageFiles
        String startDate = getCellValueAsString(row.getCell(6)); // Start Date
        String endDate = getCellValueAsString(row.getCell(7)); // End Date
        String startTime = getCellValueAsString(row.getCell(8)); // Start Time
        String endTime = getCellValueAsString(row.getCell(9)); // End Time
        String daysOfWeek = getCellValueAsString(row.getCell(10)); // Days of Week

        // Skip rows marked as exceeding limits
        if ("Exceeds limit".equals(seqNo)) {
            log.info("Skipping row marked as exceeding package limit in sheet: {}", sheetName);
            return null;
        }

        // Validate required fields before creating object
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("FullName is required at row " + (rowIndex + 1));
        }
        if (identifierCode == null || identifierCode.trim().isEmpty()) {
            throw new IllegalArgumentException("IdentifierCode is required at row " + (rowIndex + 1));
        }
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Role is required at row " + (rowIndex + 1));
        }

        // Create RegisteredPersonExcelData object
        RegisteredPersonExcelData personData = new RegisteredPersonExcelData();
        personData.setControlPointId(controlPointId);

        // Set basic fields
        personData.setFullName(fullName.trim());
        personData.setIdentifierCode(identifierCode.trim());
        personData.setRole(role.trim());
        personData.setPhone(phone != null ? phone.trim() : null);

        // Process face image files
        if (faceImageFiles != null && !faceImageFiles.trim().isEmpty()) {
            MultipartFile[] faceImages = mapFaceImages(faceImageFiles, contents);
            personData.setFaceImageFiles(faceImages);
        }

        // Parse date and time fields safely
        try {
            if (startDate != null && !startDate.trim().isEmpty()) {
                personData.setStartDate(parseLocalDate(startDate.trim()));
            }
        } catch (Exception e) {
            log.warn("Invalid Start Date format '{}' at row {}: {}", startDate, rowIndex + 1, e.getMessage());
        }

        try {
            if (endDate != null && !endDate.trim().isEmpty()) {
                personData.setEndDate(parseLocalDate(endDate.trim()));
            }
        } catch (Exception e) {
            log.warn("Invalid End Date format '{}' at row {}: {}", endDate, rowIndex + 1, e.getMessage());
        }

        try {
            if (startTime != null && !startTime.trim().isEmpty()) {
                personData.setStartTime(parseLocalTime(startTime.trim()));
            }
        } catch (Exception e) {
            log.warn("Invalid Start Time format '{}' at row {}: {}", startTime, rowIndex + 1, e.getMessage());
        }

        try {
            if (endTime != null && !endTime.trim().isEmpty()) {
                personData.setEndTime(parseLocalTime(endTime.trim()));
            }
        } catch (Exception e) {
            log.warn("Invalid End Time format '{}' at row {}: {}", endTime, rowIndex + 1, e.getMessage());
        }

        // Set days of week
        if (daysOfWeek != null && !daysOfWeek.trim().isEmpty()) {
            personData.setDaysOfWeek(daysOfWeek.trim());
        }

        return personData;
    }

    /**
     * Converts RegisteredPersonExcelData to RegisteredPersonRequest for API
     * processing
     */
    private RegisteredPersonRequest convertToRegisteredPersonRequest(RegisteredPersonExcelData personData,
            ZipContents contents, Long customerPackageId) throws Exception {

        RegisteredPersonRequest request = new RegisteredPersonRequest();
        request.setFullName(personData.getFullName());
        request.setCustomerPackageID(customerPackageId);
        request.setIdentifierCode(personData.getIdentifierCode());
        request.setRole(personData.getRole());
        request.setPhone(personData.getPhone());
        request.setIsActive(true); // Default to active

        // Set control point ID as string
        if (personData.getControlPointId() != null) {
            request.setControlPointIds(personData.getControlPointId().toString());
        }

        // Set face image files
        request.setFaceImageFiles(personData.getFaceImageFiles());

        return request;
    }

    /**
     * Extracts control point ID from sheet name
     * Examples: "RegisteredPerson_CP40" -> 40, "RegisteredPerson" -> null
     */
    private Integer extractControlPointIdFromSheetName(String sheetName) {
        if (sheetName == null || !sheetName.contains("_CP")) {
            return null;
        }

        try {
            String cpPart = sheetName.substring(sheetName.indexOf("_CP") + 3);
            return Integer.parseInt(cpPart);
        } catch (Exception e) {
            log.warn("Could not extract control point ID from sheet name: {}", sheetName);
            return null;
        }
    }

    /**
     * Helper method to parse LocalDate safely
     */
    private java.time.LocalDate parseLocalDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            // Try different date formats
            if (value.matches("\\d{4}-\\d{2}-\\d{2}")) {
                return java.time.LocalDate.parse(value);
            }
            // Add more date formats as needed
            return null;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid date format: " + value);
        }
    }

    /**
     * Helper method to parse LocalTime safely
     */
    private java.time.LocalTime parseLocalTime(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            // Try different time formats
            if (value.matches("\\d{2}:\\d{2}:\\d{2}")) {
                return java.time.LocalTime.parse(value);
            }
            if (value.matches("\\d{2}:\\d{2}")) {
                return java.time.LocalTime.parse(value + ":00");
            }
            return null;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid time format: " + value);
        }
    }

    /**
     * Maps face image file name from Excel to actual image file in ZIP
     * Only handles single file now (not comma-separated list)
     */
    private MultipartFile[] mapFaceImages(String faceImageFiles, ZipContents contents) {
        List<MultipartFile> imageFiles = new ArrayList<>();

        // Split by comma to handle multiple images
        String[] imageNames = faceImageFiles.split(",");

        for (String imageName : imageNames) {
            String trimmedName = imageName.trim();
            if (!trimmedName.isEmpty()) {
                MultipartFile imageFile = contents.getImageFiles().get(trimmedName);
                if (imageFile != null) {
                    imageFiles.add(imageFile);
                    log.debug("Mapped image file: {}", trimmedName);
                } else {
                    log.warn("Image file '{}' specified in Excel but not found in ZIP", trimmedName);
                }
            }
        }

        return imageFiles.toArray(new MultipartFile[0]);
    }

    /**
     * Determines content type based on file extension
     */
    private String getImageContentType(String filename) {
        String lowerFilename = filename.toLowerCase();
        if (lowerFilename.endsWith(".jpg") || lowerFilename.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (lowerFilename.endsWith(".png")) {
            return "image/png";
        } else if (lowerFilename.endsWith(".gif")) {
            return "image/gif";
        }
        return "application/octet-stream";
    }

    /**
     * Check if a row is empty (updated for new template with 11 columns)
     */
    private boolean isRowEmpty(Row row) {
        if (row == null)
            return true;

        for (int cellIndex = 0; cellIndex < 11; cellIndex++) { // Updated to 11 columns
            Cell cell = row.getCell(cellIndex);
            if (cell != null && !getCellValueAsString(cell).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Get cell value as string
     */
    private String getCellValueAsString(Cell cell) {
        if (cell == null)
            return "";

        switch (cell.getCellType()) {
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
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

    /**
     * Inner class to hold ZIP file contents
     */
    private static class ZipContents {
        private MultipartFile excelFile;
        private Map<String, MultipartFile> imageFiles = new HashMap<>();

        public MultipartFile getExcelFile() {
            return excelFile;
        }

        public Map<String, MultipartFile> getImageFiles() {
            return imageFiles;
        }
    }

    /**
     * Simple implementation of MultipartFile for holding file data in memory
     */
    private static class InMemoryMultipartFile implements MultipartFile {
        private final String name;
        private final String originalFilename;
        private final String contentType;
        private final byte[] content;

        public InMemoryMultipartFile(String name, String originalFilename, String contentType, byte[] content) {
            this.name = name != null ? name : "";
            this.originalFilename = originalFilename;
            this.contentType = contentType;
            this.content = content != null ? content : new byte[0];
        }

        @Override
        @NonNull
        public String getName() {
            return name;
        }

        @Override
        public String getOriginalFilename() {
            return originalFilename;
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public boolean isEmpty() {
            return content.length == 0;
        }

        @Override
        public long getSize() {
            return content.length;
        }

        @Override
        @NonNull
        public byte[] getBytes() throws IOException {
            return content.clone();
        }

        @Override
        @NonNull
        public InputStream getInputStream() throws IOException {
            return new ByteArrayInputStream(content);
        }

        @Override
        @SuppressWarnings("null")
        public void transferTo(java.io.File dest) throws IOException, IllegalStateException {
            throw new UnsupportedOperationException("transferTo is not supported");
        }
    }
}
