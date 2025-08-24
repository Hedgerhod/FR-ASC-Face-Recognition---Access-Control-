package com.fracs.access_control_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletResponse;
import vn.edu.fpt.model.dtos.AccessLogDTO;
import vn.edu.fpt.model.enums.AccessDirection;

@ExtendWith(MockitoExtension.class)
class ExcelServiceImplTest {

  @Mock
  private AccessLogService accessLogService;

  @Mock
  private HttpServletResponse response;

  @InjectMocks
  private ExcelServiceImpl excelService;

  private List<AccessLogDTO> mockAccessLogs;
  private ByteArrayOutputStream outputStream;

  @BeforeEach
  void setUp() {
    // Setup mock access logs
    mockAccessLogs = new ArrayList<>();
    for (int i = 1; i <= 3; i++) {
      AccessLogDTO log = new AccessLogDTO();
      log.setId(i);
      log.setPersonName("Person " + i);
      log.setControlPointName("Control Point " + i);
      log.setAccessTime(Instant.now());
      log.setAccessResult("GRANTED");
      log.setAccessDirection(AccessDirection.CHECK_IN);
      mockAccessLogs.add(log);
    }

    // Setup output stream
    outputStream = new ByteArrayOutputStream();
  }

  @Test
  void exportAccessLogsByCustomerPackageId_Success() throws IOException {
    // Arrange
    Long customerPackageId = 1L;
    Page<AccessLogDTO> mockPage = new PageImpl<>(mockAccessLogs);
    when(accessLogService.getAccessLogsByCustomerPackageId(eq(customerPackageId), any(PageRequest.class)))
        .thenReturn(mockPage);
    when(response.getOutputStream()).thenReturn(new MockServletOutputStream(outputStream));

    // Act
    excelService.exportAccessLogsByCustomerPackageId(customerPackageId, response);

    // Assert
    verify(accessLogService).getAccessLogsByCustomerPackageId(eq(customerPackageId), any(PageRequest.class));
    verify(response).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    verify(response).setHeader("Content-Disposition", "attachment; filename=access_logs.xlsx");
    verify(response).getOutputStream();
    assertTrue(outputStream.size() > 0); // Excel file was written
  }

  @Test
  void exportAccessLogsByCustomerPackageId_NullCustomerPackageId() {
    // Act & Assert
    ResponseStatusException exception = assertThrows(ResponseStatusException.class,
        () -> excelService.exportAccessLogsByCustomerPackageId(null, response));

    assertEquals("Customer Package ID is required", exception.getReason());
    verify(accessLogService, never()).getAccessLogsByCustomerPackageId(any(), any());
  }

  @Test
  void exportAccessLogsByCustomerPackageId_EmptyLogs() {
    // Arrange
    Long customerPackageId = 1L;
    Page<AccessLogDTO> emptyPage = new PageImpl<>(new ArrayList<>());
    when(accessLogService.getAccessLogsByCustomerPackageId(eq(customerPackageId), any(PageRequest.class)))
        .thenReturn(emptyPage);

    // Act & Assert
    ResponseStatusException exception = assertThrows(ResponseStatusException.class,
        () -> excelService.exportAccessLogsByCustomerPackageId(customerPackageId, response));

    assertEquals("No access logs found for the given Customer Package ID", exception.getReason());
    verify(accessLogService).getAccessLogsByCustomerPackageId(eq(customerPackageId), any(PageRequest.class));
  }

  @Test
  void exportAccessLogsByCustomerPackageId_IOException() throws IOException {
    // Arrange
    Long customerPackageId = 1L;
    Page<AccessLogDTO> mockPage = new PageImpl<>(mockAccessLogs);
    when(accessLogService.getAccessLogsByCustomerPackageId(eq(customerPackageId), any(PageRequest.class)))
        .thenReturn(mockPage);
    when(response.getOutputStream()).thenThrow(new IOException("Output stream error"));

    // Act & Assert
    ResponseStatusException exception = assertThrows(ResponseStatusException.class,
        () -> excelService.exportAccessLogsByCustomerPackageId(customerPackageId, response));

    assertEquals("Error generating Excel file", exception.getReason());
    verify(accessLogService).getAccessLogsByCustomerPackageId(eq(customerPackageId), any(PageRequest.class));
  }

  @Test
  void exportAccessLogsByCustomerPackageId_ServiceException() {
    // Arrange
    Long customerPackageId = 1L;
    when(accessLogService.getAccessLogsByCustomerPackageId(eq(customerPackageId), any(PageRequest.class)))
        .thenThrow(new RuntimeException("Database error"));

    // Act & Assert
    ResponseStatusException exception = assertThrows(ResponseStatusException.class,
        () -> excelService.exportAccessLogsByCustomerPackageId(customerPackageId, response));

    assertEquals("Error generating Excel file", exception.getReason());
    verify(accessLogService).getAccessLogsByCustomerPackageId(eq(customerPackageId), any(PageRequest.class));
  }

  @Test
  void exportAccessLogsBySearchCriteria_Success() throws IOException {
    // Arrange
    Long customerPackageId = 1L;
    Integer personId = 1;
    Integer controlPointId = 1;
    String accessResult = "GRANTED";
    AccessDirection accessDirection = AccessDirection.CHECK_IN;
    LocalDateTime startTime = LocalDateTime.now().minusDays(7);
    LocalDateTime endTime = LocalDateTime.now();
    String personName = "Test Person";

    when(accessLogService.searchAccessLogsWithoutPagination(
        customerPackageId, personId, controlPointId, accessResult,
        accessDirection, startTime, endTime, personName))
        .thenReturn(mockAccessLogs);
    when(response.getOutputStream()).thenReturn(new MockServletOutputStream(outputStream));

    // Act
    excelService.exportAccessLogsBySearchCriteria(
        customerPackageId, personId, controlPointId, accessResult,
        accessDirection, startTime, endTime, personName, response);

    // Assert
    verify(accessLogService).searchAccessLogsWithoutPagination(
        customerPackageId, personId, controlPointId, accessResult,
        accessDirection, startTime, endTime, personName);
    verify(response).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    verify(response).setHeader("Content-Disposition", "attachment; filename=access_logs.xlsx");
    verify(response).getOutputStream();
    assertTrue(outputStream.size() > 0); // Excel file was written
  }

  @Test
  void exportAccessLogsBySearchCriteria_EmptyLogs() {
    // Arrange
    Long customerPackageId = 1L;
    Integer personId = 1;
    Integer controlPointId = 1;
    String accessResult = "GRANTED";
    AccessDirection accessDirection = AccessDirection.CHECK_IN;
    LocalDateTime startTime = LocalDateTime.now().minusDays(7);
    LocalDateTime endTime = LocalDateTime.now();
    String personName = "Test Person";

    when(accessLogService.searchAccessLogsWithoutPagination(
        customerPackageId, personId, controlPointId, accessResult,
        accessDirection, startTime, endTime, personName))
        .thenReturn(new ArrayList<>());

    // Act & Assert
    ResponseStatusException exception = assertThrows(ResponseStatusException.class,
        () -> excelService.exportAccessLogsBySearchCriteria(
            customerPackageId, personId, controlPointId, accessResult,
            accessDirection, startTime, endTime, personName, response));

    assertEquals("No access logs found for the given criteria", exception.getReason());
    verify(accessLogService).searchAccessLogsWithoutPagination(
        customerPackageId, personId, controlPointId, accessResult,
        accessDirection, startTime, endTime, personName);
  }

  @Test
  void exportAccessLogsBySearchCriteria_IOException() throws IOException {
    // Arrange
    Long customerPackageId = 1L;
    Integer personId = 1;
    Integer controlPointId = 1;
    String accessResult = "GRANTED";
    AccessDirection accessDirection = AccessDirection.CHECK_IN;
    LocalDateTime startTime = LocalDateTime.now().minusDays(7);
    LocalDateTime endTime = LocalDateTime.now();
    String personName = "Test Person";

    when(accessLogService.searchAccessLogsWithoutPagination(
        customerPackageId, personId, controlPointId, accessResult,
        accessDirection, startTime, endTime, personName))
        .thenReturn(mockAccessLogs);
    when(response.getOutputStream()).thenThrow(new IOException("Output stream error"));

    // Act & Assert
    ResponseStatusException exception = assertThrows(ResponseStatusException.class,
        () -> excelService.exportAccessLogsBySearchCriteria(
            customerPackageId, personId, controlPointId, accessResult,
            accessDirection, startTime, endTime, personName, response));

    assertEquals("Error generating Excel file", exception.getReason());
    verify(accessLogService).searchAccessLogsWithoutPagination(
        customerPackageId, personId, controlPointId, accessResult,
        accessDirection, startTime, endTime, personName);
  }

  @Test
  void exportAccessLogsBySearchCriteria_ServiceException() {
    // Arrange
    Long customerPackageId = 1L;
    Integer personId = 1;
    Integer controlPointId = 1;
    String accessResult = "GRANTED";
    AccessDirection accessDirection = AccessDirection.CHECK_IN;
    LocalDateTime startTime = LocalDateTime.now().minusDays(7);
    LocalDateTime endTime = LocalDateTime.now();
    String personName = "Test Person";

    when(accessLogService.searchAccessLogsWithoutPagination(
        customerPackageId, personId, controlPointId, accessResult,
        accessDirection, startTime, endTime, personName))
        .thenThrow(new RuntimeException("Database error"));

    // Act & Assert
    ResponseStatusException exception = assertThrows(ResponseStatusException.class,
        () -> excelService.exportAccessLogsBySearchCriteria(
            customerPackageId, personId, controlPointId, accessResult,
            accessDirection, startTime, endTime, personName, response));

    assertEquals("Error generating Excel file", exception.getReason());
    verify(accessLogService).searchAccessLogsWithoutPagination(
        customerPackageId, personId, controlPointId, accessResult,
        accessDirection, startTime, endTime, personName);
  }

  @Test
  void exportAccessLogsBySearchCriteria_NullParameters() throws IOException {
    // Arrange - Test with all null parameters
    when(accessLogService.searchAccessLogsWithoutPagination(
        null, null, null, null, null, null, null, null))
        .thenReturn(mockAccessLogs);
    when(response.getOutputStream()).thenReturn(new MockServletOutputStream(outputStream));

    // Act
    excelService.exportAccessLogsBySearchCriteria(
        null, null, null, null, null, null, null, null, response);

    // Assert
    verify(accessLogService).searchAccessLogsWithoutPagination(
        null, null, null, null, null, null, null, null);
    verify(response).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    verify(response).setHeader("Content-Disposition", "attachment; filename=access_logs.xlsx");
    assertTrue(outputStream.size() > 0);
  }

  @Test
  void exportAccessLogsBySearchCriteria_MixedAccessResults() throws IOException {
    // Arrange - Create logs with different access results
    List<AccessLogDTO> mixedLogs = new ArrayList<>();

    AccessLogDTO grantedLog = new AccessLogDTO();
    grantedLog.setId(1);
    grantedLog.setPersonName("Person 1");
    grantedLog.setControlPointName("Control Point 1");
    grantedLog.setAccessTime(Instant.now());
    grantedLog.setAccessResult("GRANTED");
    grantedLog.setAccessDirection(AccessDirection.CHECK_IN);
    mixedLogs.add(grantedLog);

    AccessLogDTO deniedLog = new AccessLogDTO();
    deniedLog.setId(2);
    deniedLog.setPersonName("Person 2");
    deniedLog.setControlPointName("Control Point 2");
    deniedLog.setAccessTime(Instant.now());
    deniedLog.setAccessResult("DENIED");
    deniedLog.setAccessDirection(AccessDirection.CHECK_OUT);
    mixedLogs.add(deniedLog);

    when(accessLogService.searchAccessLogsWithoutPagination(
        1L, null, null, null, null, null, null, null))
        .thenReturn(mixedLogs);
    when(response.getOutputStream()).thenReturn(new MockServletOutputStream(outputStream));

    // Act
    excelService.exportAccessLogsBySearchCriteria(
        1L, null, null, null, null, null, null, null, response);

    // Assert
    verify(accessLogService).searchAccessLogsWithoutPagination(
        1L, null, null, null, null, null, null, null);
    verify(response).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    assertTrue(outputStream.size() > 0);
  }

  // Helper class to mock ServletOutputStream
  private static class MockServletOutputStream extends jakarta.servlet.ServletOutputStream {
    private final ByteArrayOutputStream outputStream;

    public MockServletOutputStream(ByteArrayOutputStream outputStream) {
      this.outputStream = outputStream;
    }

    @Override
    public void write(int b) throws IOException {
      outputStream.write(b);
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
      outputStream.write(b, off, len);
    }

    @Override
    public boolean isReady() {
      return true;
    }

    @Override
    public void setWriteListener(jakarta.servlet.WriteListener writeListener) {
      // Not implemented for test
    }
  }
}
