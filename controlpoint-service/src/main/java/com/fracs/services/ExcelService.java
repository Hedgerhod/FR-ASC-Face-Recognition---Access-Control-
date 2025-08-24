package com.fracs.services;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.Comment;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.RichTextString;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fracs.models.dtos.CellError;
import com.fracs.models.dtos.ValidationResult;

import vn.edu.fpt.model.requests.ControlPointRequest;

@Service
public class ExcelService {
    /**
     * Generates a template Excel file for Control Point data import
     * 
     * @return ByteArrayInputStream containing the Excel file
     * @throws IOException if there is an error generating the Excel file
     */
    public ByteArrayInputStream generateControlPointTemplate() throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Control Point");

            // Create cell styles for header
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            // Create header row
            Row headerRow = sheet.createRow(0);

            // Create columns with headers
            String[] columns = { "Name", "Location", "Description" };

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);

                // Add comments with instructions for each column
                CreationHelper factory = workbook.getCreationHelper();
                ClientAnchor anchor = factory.createClientAnchor();
                anchor.setCol1(cell.getColumnIndex());
                anchor.setCol2(cell.getColumnIndex() + 3);
                anchor.setRow1(cell.getRowIndex());
                anchor.setRow2(cell.getRowIndex() + 3);

                Drawing<?> drawing = sheet.createDrawingPatriarch();
                Comment comment = drawing.createCellComment(anchor);

                RichTextString commentText;
                switch (i) {
                    case 0: // Name
                        commentText = factory.createRichTextString(
                                "Control Point name (required)\n" +
                                        "Examples: Main Door, Meeting Room, Working Area");
                        break;
                    case 1: // Location
                        commentText = factory.createRichTextString(
                                "Control Point location (optional)\n" +
                                        "Examples: 1st Floor, Zone A, Building B");
                        break;
                    case 2: // Description
                        commentText = factory.createRichTextString(
                                "Description of Control Point (optional)\n" +
                                        "Example: Access control point for office area");
                        break;
                    default:
                        commentText = factory.createRichTextString("");
                }
                comment.setString(commentText);
                comment.setAuthor("System");
                cell.setCellComment(comment);
            } // Example data for first row
            Row exampleRow = sheet.createRow(1);
            exampleRow.createCell(0).setCellValue("Main Door");
            exampleRow.createCell(1).setCellValue("1st Floor");
            exampleRow.createCell(2).setCellValue("Main access control point");

            // Auto size columns
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Add instruction row for guidance
            CellStyle instructionStyle = workbook.createCellStyle();
            Font instructionFont = workbook.createFont();
            instructionFont.setItalic(true);
            instructionFont.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
            instructionStyle.setFont(instructionFont);

            // Write the output
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);

            return new ByteArrayInputStream(outputStream.toByteArray());
        }
    }

    /**
     * Validates an Excel file for control point import
     *
     * @param file              Excel file to validate
     * @param customerPackageID Customer package ID
     * @return ValidationResult containing validation status and errors
     */
    public ValidationResult validateExcelFile(MultipartFile file, Long customerPackageID) throws IOException {
        List<ControlPointRequest> validControlPoints = new ArrayList<>();
        List<CellError> cellErrors = new ArrayList<>(); // List of cell errors with messages
        int errorCount = 0;

        try (InputStream is = file.getInputStream();
                Workbook workbook = WorkbookFactory.create(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            int rowIndex = 0;

            // Skip header row
            Iterator<Row> rowIterator = sheet.iterator();
            if (rowIterator.hasNext()) {
                rowIterator.next(); // Skip header
            }

            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                rowIndex++;

                if (isRowEmpty(row)) {
                    continue;
                }

                boolean hasErrors = false; // Validate name (required)
                Cell nameCell = row.getCell(0);
                String name = getCellStringValue(nameCell);
                if (name == null || name.trim().isEmpty()) {
                    cellErrors.add(new CellError(rowIndex, 0,
                            "Error: Control Point name is required and cannot be empty"));
                    errorCount++;
                    hasErrors = true;
                }

                // Add other validations if needed
                // For example, validate that location or description meet certain criteria
                // Example for location validation (uncomment if needed) // Cell locationCell =
                // row.getCell(1);
                // String location = getCellStringValue(locationCell);
                // if (location != null && location.length() > 100) {
                // cellErrors.add(new CellError(rowIndex, 1, "Error: Location cannot exceed 100
                // characters"));
                // errorCount++;
                // hasErrors = true;
                // }

                // If no errors, create a valid control point request
                if (!hasErrors) {
                    ControlPointRequest controlPoint = new ControlPointRequest();
                    controlPoint.setName(name);
                    controlPoint.setLocation(getCellStringValue(row.getCell(1)));
                    controlPoint.setDescription(getCellStringValue(row.getCell(2)));
                    controlPoint.setCustomerPackageID(customerPackageID);
                    validControlPoints.add(controlPoint);
                }
            }

            // If there are no errors, return a valid result
            if (cellErrors.isEmpty()) {
                return new ValidationResult(true, validControlPoints, null, 0);
            }

            // Otherwise, create a new workbook with errors highlighted
            return createErrorWorkbook(file, cellErrors, errorCount);
        }
    }

    /**
     * Creates a workbook with error cells highlighted in red
     *
     * @param file       Original Excel file
     * @param cellErrors List of cell errors containing row, column, and error
     *                   message
     * @param errorCount Total number of errors
     * @return ValidationResult with error file
     */
    private ValidationResult createErrorWorkbook(
            MultipartFile file,
            List<CellError> cellErrors,
            int errorCount) throws IOException {

        try (InputStream is = file.getInputStream();
                Workbook workbook = WorkbookFactory.create(is);
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.getSheetAt(0);

            // Create error cell style
            CellStyle errorStyle = workbook.createCellStyle();
            errorStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
            errorStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Create helpers for comments
            CreationHelper factory = workbook.getCreationHelper();
            Drawing<?> drawing = sheet.createDrawingPatriarch();

            // Apply error style to cells with errors
            for (CellError cellError : cellErrors) {
                int rowIndex = cellError.getRowIndex();
                int colIndex = cellError.getColIndex();
                String errorMessage = cellError.getErrorMessage();

                Row row = sheet.getRow(rowIndex);
                if (row != null) {
                    Cell cell = row.getCell(colIndex);
                    if (cell == null) {
                        cell = row.createCell(colIndex);
                    }
                    cell.setCellStyle(errorStyle);

                    // Add comment to explain the error
                    ClientAnchor anchor = factory.createClientAnchor();
                    anchor.setCol1(cell.getColumnIndex());
                    anchor.setCol2(cell.getColumnIndex() + 3);
                    anchor.setRow1(cell.getRowIndex());
                    anchor.setRow2(cell.getRowIndex() + 3);

                    Comment comment = drawing.createCellComment(anchor);
                    RichTextString commentText = factory.createRichTextString(errorMessage);
                    comment.setString(commentText);
                    comment.setAuthor("System");
                    cell.setCellComment(comment);
                }
            }

            // Write to output stream
            workbook.write(outputStream);

            // Return validation result with error file
            return new ValidationResult(
                    false,
                    new ArrayList<>(),
                    new ByteArrayInputStream(outputStream.toByteArray()),
                    errorCount);
        }
    }

    /**
     * Gets string value from a cell, handling different cell types
     */
    private String getCellStringValue(Cell cell) {
        if (cell == null) {
            return null;
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toString();
                }
                return String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return null;
        }
    }

    /**
     * Checks if a row is empty
     */
    private boolean isRowEmpty(Row row) {
        if (row == null) {
            return true;
        }

        for (int i = 0; i < 3; i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }
}
