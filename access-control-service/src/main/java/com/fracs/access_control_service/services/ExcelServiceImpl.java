package com.fracs.access_control_service.services;

import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.fpt.model.enums.AccessDirection;

import java.io.OutputStream;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExcelServiceImpl implements ExcelService {

    @Autowired
    private AccessLogService accessLogService;


    @Override
    public void exportAccessLogsByCustomerPackageId(Long customerPackageId, HttpServletResponse response) {
        try {
            if (customerPackageId == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer Package ID is required");
            }

            Pageable pageable = PageRequest.of(0, Integer.MAX_VALUE);
            var logs = accessLogService.getAccessLogsByCustomerPackageId(customerPackageId, pageable);

            if (logs.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No access logs found for the given Customer Package ID");
            }

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Access Logs");
            Row headerRow = sheet.createRow(0);
            String[] headers = {"Person Name", "Control Point", "Access Time", "Access Result", "Access Direction"};

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setWrapText(true);
            for (var log : logs) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(log.getPersonName());
                row.createCell(1).setCellValue(log.getControlPointName());
                row.createCell(2).setCellValue(log.getAccessTime().toString());
                row.createCell(3).setCellValue(log.getAccessResult());
                row.createCell(4).setCellValue(log.getAccessDirection().toString());

                for (int i = 0; i < headers.length; i++) {
                    row.getCell(i).setCellStyle(dataStyle);
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=access_logs.xlsx");
            try (OutputStream out = response.getOutputStream()) {
                workbook.write(out);
            }
            workbook.close();
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error generating Excel file", e);
        }
    }

    @Override
    public void exportAccessLogsBySearchCriteria(Long customerPackageId, Integer personId, Integer controlPointId, String accessResult, AccessDirection accessDirection, LocalDateTime startTime, LocalDateTime endTime, String personName, HttpServletResponse response) {
        try {
            var logs = accessLogService.searchAccessLogsWithoutPagination(customerPackageId, personId, controlPointId, accessResult, accessDirection, startTime, endTime, personName);

            if (logs.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No access logs found for the given criteria");
            }

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Access Logs");
            Row headerRow = sheet.createRow(0);
            String[] headers = {"Person Name", "Control Point", "Access Time", "Access Result", "Access Direction"};

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setWrapText(true);
            for (var log : logs) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(log.getPersonName());
                row.createCell(1).setCellValue(log.getControlPointName());
                row.createCell(2).setCellValue(log.getAccessTime().toString());
                row.createCell(3).setCellValue(log.getAccessResult());
                row.createCell(4).setCellValue(log.getAccessDirection().toString());

                for (int i = 0; i < headers.length; i++) {
                    row.getCell(i).setCellStyle(dataStyle);
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=access_logs.xlsx");
            try (OutputStream out = response.getOutputStream()) {
                workbook.write(out);
            }
            workbook.close();
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error generating Excel file", e);
        }
    }
}
