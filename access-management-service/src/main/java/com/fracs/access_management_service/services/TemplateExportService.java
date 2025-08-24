package com.fracs.access_management_service.services;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.Comment;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.RichTextString;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fracs.access_management_service.clients.IControlPointClient;
import com.fracs.access_management_service.clients.ICustomerPackageClient;
import com.fracs.access_management_service.model.dtos.CustomerPackageDTO;
import com.fracs.access_management_service.model.responses.ApiResponseDTO;

import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.responses.ApiResponse;

@Service
public class TemplateExportService {

    @Autowired
    private IControlPointClient controlPointClient;

    @Autowired
    private ICustomerPackageClient customerPackageClient;

    /**
     * Generates a template Excel file with ControlPoints and multiple
     * RegisteredPerson templates
     * 
     * @param customerPackageId the customer package ID to filter active control
     *                          points and rules
     * @return ByteArrayInputStream containing the Excel file
     * @throws IOException if there is an error generating the Excel file
     */
    public ByteArrayInputStream generateRegisteredPersonTemplate(Integer customerPackageId) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {

            // Create styles
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            // Create Sheet 1: ControlPoints
            createControlPointsSheet(workbook, headerStyle, dataStyle, customerPackageId);

            // Get control points to create RegisteredPerson templates
            List<ControlPointDTO> controlPoints = getControlPoints(customerPackageId);

            // Create RegisteredPerson templates - one for each ControlPoint
            if (controlPoints != null && !controlPoints.isEmpty()) {
                for (int i = 0; i < controlPoints.size(); i++) {
                    ControlPointDTO controlPoint = controlPoints.get(i);
                    createRegisteredPersonSheetForControlPoint(workbook, headerStyle, dataStyle,
                            customerPackageId, controlPoint, i + 1);
                }
            } else {
                // Create a default RegisteredPerson sheet if no control points found
                createRegisteredPersonSheetForControlPoint(workbook, headerStyle, dataStyle,
                        customerPackageId, null, 1);
            }

            // Write to ByteArrayOutputStream
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        }
    }

    /**
     * Get control points for the given customer package
     */
    private List<ControlPointDTO> getControlPoints(Integer customerPackageId) {
        try {
            ApiResponse<List<ControlPointDTO>> response = controlPointClient
                    .getAllControlPointsByCustomerPackageId(customerPackageId);
            if (response != null && response.getData() != null) {
                return response.getData();
            }
        } catch (Exception e) {
            System.err.println("Error getting control points: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * Create a RegisteredPerson sheet for a specific control point
     */
    private void createRegisteredPersonSheetForControlPoint(Workbook workbook, CellStyle headerStyle,
            CellStyle dataStyle, Integer customerPackageId, ControlPointDTO controlPoint, int sheetIndex) {
        String sheetName = "RegisteredPerson";
        if (controlPoint != null) {
            sheetName = "RegisteredPerson_CP" + controlPoint.getId();
        } else if (sheetIndex > 1) {
            sheetName = "RegisteredPerson_" + sheetIndex;
        }

        Sheet sheet = workbook.createSheet(sheetName);

        // Get customer package information to determine maxUsers limit
        Integer maxUsers = getCustomerPackageMaxUsers(customerPackageId);

        // Add an information row at the top
        Row infoRow = sheet.createRow(0);
        Cell infoCell = infoRow.createCell(0);
        String limitInfo;
        if (maxUsers != null) {
            limitInfo = "INFO: Your package allows a maximum of " + maxUsers + " users. Rows after row "
                    + maxUsers + " will be disabled.";
        } else {
            limitInfo = "INFO: Unable to connect to package service or your package has no user limit.";
        }

        if (controlPoint != null) {
            limitInfo += " This template is for Control Point: " + controlPoint.getName() + " (ID: "
                    + controlPoint.getId() + ")";
        }

        infoCell.setCellValue(limitInfo);

        // Style the info cell
        CellStyle infoStyle = workbook.createCellStyle();
        infoStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        infoStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font infoFont = workbook.createFont();
        infoFont.setBold(true);
        infoFont.setColor(IndexedColors.DARK_BLUE.getIndex());
        infoStyle.setFont(infoFont);
        infoStyle.setBorderTop(BorderStyle.THIN);
        infoStyle.setBorderBottom(BorderStyle.THIN);
        infoStyle.setBorderLeft(BorderStyle.THIN);
        infoStyle.setBorderRight(BorderStyle.THIN);
        infoCell.setCellStyle(infoStyle);

        // Merge cells for better display
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 10));

        // Create header row (moved to row 1) with new fields from ControlPointRules
        Row headerRow = sheet.createRow(1);
        String[] headers = { "No.", "FullName", "IdentifierCode", "Role", "Phone",
                "FaceImageFiles", "Start Date", "End Date", "Start Time", "End Time", "Days of Week" };

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);

            // Add comments with instructions
            CreationHelper factory = workbook.getCreationHelper();
            ClientAnchor anchor = factory.createClientAnchor();
            anchor.setCol1(cell.getColumnIndex());
            anchor.setCol2(cell.getColumnIndex() + 3);
            anchor.setRow1(cell.getRowIndex());
            anchor.setRow2(cell.getRowIndex() + 5);

            Drawing<?> drawing = sheet.createDrawingPatriarch();
            Comment comment = drawing.createCellComment(anchor);

            RichTextString commentText;
            switch (i) {
                case 0: // No.
                    commentText = factory.createRichTextString("Sequential number (1, 2, 3, ...)\n\nPackage limit: "
                            + (maxUsers != null ? maxUsers : "no limit") + " users");
                    break;
                case 1: // FullName
                    commentText = factory.createRichTextString(
                            "Full name of the person allowed access (required)\nCannot be null\nExample: John Doe");
                    break;
                case 2: // IdentifierCode
                    commentText = factory.createRichTextString(
                            "Identifier code managed by the importer (required)\nCannot be null\nExample: EMP001, STU001");
                    break;
                case 3: // Role
                    commentText = factory.createRichTextString(
                            "Role of the person (required)\nCannot be null\nExample: EMPLOYEE, STUDENT, VISITOR");
                    break;
                case 4: // Phone
                    commentText = factory.createRichTextString("Phone number (optional)\nExample: +84123456789");
                    break;
                case 5: // FaceImageFiles
                    commentText = factory.createRichTextString(
                            "Face image file names (optional)\nExample: sample_person.jpg\nImages should be placed in face_images folder");
                    break;
                case 6: // Start Date
                    commentText = factory.createRichTextString(
                            "Start date for access (optional)\nFormat: YYYY-MM-DD\nExample: 2025-01-01\nNote: null = 24/7 unlimited access");
                    break;
                case 7: // End Date
                    commentText = factory.createRichTextString(
                            "End date for access (optional)\nFormat: YYYY-MM-DD\nExample: 2025-12-31\nNote: null = 24/7 unlimited access");
                    break;
                case 8: // Start Time
                    commentText = factory.createRichTextString(
                            "Start time for access (optional)\nFormat: HH:MM:SS\nExample: 08:00:00\nNote: null = 24/7 unlimited access");
                    break;
                case 9: // End Time
                    commentText = factory.createRichTextString(
                            "End time for access (optional)\nFormat: HH:MM:SS\nExample: 18:00:00\nNote: null = 24/7 unlimited access");
                    break;
                case 10: // Days of Week
                    commentText = factory.createRichTextString(
                            "Days of week for access (optional)\nExample: MON,TUE,WED,THU,FRI or WEEKEND\nNote: null = 24/7 unlimited access");
                    break;
                default:
                    commentText = factory.createRichTextString("");
            }

            comment.setString(commentText);
            cell.setCellComment(comment);
        }

        // Add sample data row at row 2 (first data row after header)
        addSampleDataRowForControlPoint(sheet, dataStyle, 2, controlPoint, maxUsers);

        // Add additional rows based on maxUsers limit
        addRowsWithMaxUsersLimit(sheet, dataStyle, maxUsers, 3); // Start from row 3 (after sample)

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
            // Set minimum width for better readability
            if (sheet.getColumnWidth(i) < 3000) {
                sheet.setColumnWidth(i, 3000);
            }
        }
    }

    /**
     * Add sample data row for a specific control point
     */
    private void addSampleDataRowForControlPoint(Sheet sheet, CellStyle dataStyle, int rowIndex,
            ControlPointDTO controlPoint, Integer maxUsers) {
        Row row = sheet.createRow(rowIndex);

        // Sample data
        String[] values = {
                "1", // No.
                "John Doe", // FullName
                "EMP001", // IdentifierCode
                "EMPLOYEE", // Role
                "+84123456789", // Phone
                "sample_person.jpg", // FaceImageFiles
                "2025-01-01", // Start Date
                "2025-12-31", // End Date
                "08:00:00", // Start Time
                "18:00:00", // End Time
                "MON,TUE,WED,THU,FRI" // Days of Week
        };

        for (int i = 0; i < values.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(values[i]);
            cell.setCellStyle(dataStyle);
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        // Add borders
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);

        return headerStyle;
    }

    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setAlignment(HorizontalAlignment.LEFT);
        dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        // Add borders
        dataStyle.setBorderTop(BorderStyle.THIN);
        dataStyle.setBorderBottom(BorderStyle.THIN);
        dataStyle.setBorderLeft(BorderStyle.THIN);
        dataStyle.setBorderRight(BorderStyle.THIN);

        return dataStyle;
    }

    private void createControlPointsSheet(Workbook workbook, CellStyle headerStyle, CellStyle dataStyle,
            Integer customerPackageId) {
        Sheet sheet = workbook.createSheet("ControlPoints");

        // Make sheet read-only
        sheet.protectSheet("readonly");

        // Create header row
        Row headerRow = sheet.createRow(0);
        String[] headers = { "ID", "Name", "Location", "Description" };

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Create color map for control points
        Map<String, IndexedColors> colorMap = createControlPointColorMap();

        // Get active control points data
        try {
            ApiResponse<List<ControlPointDTO>> response = controlPointClient
                    .getAllControlPointsByCustomerPackageId(customerPackageId);
            if (response != null && response.getData() != null) {
                List<ControlPointDTO> controlPoints = response.getData();

                for (int i = 0; i < controlPoints.size(); i++) {
                    Row row = sheet.createRow(i + 1);
                    ControlPointDTO cp = controlPoints.get(i);

                    // Create colored cell style for this control point
                    IndexedColors color = getColorForControlPoint(i, colorMap);
                    CellStyle coloredDataStyle = createColoredDataStyle(workbook, color);

                    Cell cell0 = row.createCell(0);
                    cell0.setCellValue(cp.getId() != null ? cp.getId() : 0);
                    cell0.setCellStyle(coloredDataStyle);

                    Cell cell1 = row.createCell(1);
                    cell1.setCellValue(cp.getName() != null ? cp.getName() : "");
                    cell1.setCellStyle(coloredDataStyle);

                    Cell cell2 = row.createCell(2);
                    cell2.setCellValue(cp.getLocation() != null ? cp.getLocation() : "");
                    cell2.setCellStyle(coloredDataStyle);

                    Cell cell3 = row.createCell(3);
                    cell3.setCellValue(cp.getDescription() != null ? cp.getDescription() : "");
                    cell3.setCellStyle(coloredDataStyle);
                }
            }
        } catch (Exception e) {
            // Add error message in case of API failure
            Row errorRow = sheet.createRow(1);
            Cell errorCell = errorRow.createCell(0);
            errorCell.setCellValue("Error loading control points: " + e.getMessage());
            errorCell.setCellStyle(dataStyle);
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private Map<String, IndexedColors> createControlPointColorMap() {
        Map<String, IndexedColors> colorMap = new HashMap<>();
        IndexedColors[] colors = {
                IndexedColors.LIGHT_GREEN, IndexedColors.LIGHT_YELLOW, IndexedColors.LIGHT_ORANGE,
                IndexedColors.ROSE, IndexedColors.LAVENDER, IndexedColors.PALE_BLUE,
                IndexedColors.LIGHT_CORNFLOWER_BLUE, IndexedColors.AQUA, IndexedColors.LIME,
                IndexedColors.LIGHT_TURQUOISE
        };

        for (int i = 0; i < colors.length; i++) {
            colorMap.put("cp_" + i, colors[i]);
        }
        return colorMap;
    }

    private IndexedColors getColorForControlPoint(int index, Map<String, IndexedColors> colorMap) {
        String key = "cp_" + (index % 10); // Cycle through 10 colors
        return colorMap.getOrDefault(key, IndexedColors.WHITE);
    }

    private CellStyle createColoredDataStyle(Workbook workbook, IndexedColors color) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        // Set background color
        style.setFillForegroundColor(color.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Add borders
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        return style;
    }

    /**
     * Get customer package maxUsers information
     */
    private Integer getCustomerPackageMaxUsers(Integer customerPackageId) {
        try {
            ResponseEntity<ApiResponseDTO<CustomerPackageDTO>> response = customerPackageClient
                    .getCustomerPackageById(customerPackageId.longValue());

            if (response != null) {
                ApiResponseDTO<CustomerPackageDTO> responseBody = response.getBody();
                if (responseBody != null && responseBody.getData() != null) {
                    CustomerPackageDTO customerPackage = responseBody.getData();
                    return customerPackage.getMaxUsers();
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting customer package max users: " + e.getMessage());
            // Log the specific error for debugging but don't expose it to users
            System.err.println("Service may be unavailable. No user limit will be applied.");
        }
        return null; // No limit if service is unavailable
    }

    /**
     * Add additional rows with proper styling based on maxUsers limit
     */
    private void addRowsWithMaxUsersLimit(Sheet sheet, CellStyle dataStyle, Integer maxUsers, int startRow) {
        Workbook workbook = sheet.getWorkbook();

        // Create gray background style for disabled rows
        CellStyle grayedStyle = workbook.createCellStyle();
        grayedStyle.cloneStyleFrom(dataStyle);
        grayedStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        grayedStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Make font lighter for grayed out cells
        Font grayFont = workbook.createFont();
        grayFont.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
        grayedStyle.setFont(grayFont);

        // Add rows up to a reasonable limit (e.g., 100 rows total)
        int totalRows = 100;
        int allowedDataRows = maxUsers != null ? maxUsers : totalRows; // No limit if maxUsers is null

        for (int i = startRow; i <= totalRows; i++) { // Start from startRow parameter
            Row row = sheet.createRow(i);
            // Check if this row is within the allowed limit (considering the sample row at
            // row 2)
            boolean isWithinLimit = (i - 2 + 1) <= allowedDataRows; // Row 2 is the first data row (sample)
            CellStyle rowStyle = isWithinLimit ? dataStyle : grayedStyle;

            // Create empty cells with appropriate styling (11 columns for new fields)
            for (int j = 0; j < 11; j++) {
                Cell cell = row.createCell(j);
                cell.setCellStyle(rowStyle);

                if (!isWithinLimit) {
                    // Add a note in the first few cells of grayed rows
                    if (j == 0) {
                        cell.setCellValue("Exceeds limit");
                    } else if (j == 1) {
                        cell.setCellValue("Package allows only " + allowedDataRows + " users");
                    }
                }
            }
        }

        // Extra safety check: ensure the sheet is not protected
        if (sheet.getProtect()) {
            sheet.protectSheet(null); // Remove any protection that might have been accidentally applied
            System.out.println("Removed accidental protection from RegisteredPerson sheet");
        }

        System.out.println("RegisteredPerson sheet left unprotected for full user editing access");
    }

}
