package com.fracs.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import com.fracs.clients.AccessControlClient;
import com.fracs.clients.AccessManagementClient;
import com.fracs.clients.UserServiceClient;
import com.fracs.repositories.IControlPointRepository;
import com.fracs.repositories.IControlPointRuleRepository;
import com.fracs.repositories.ICustomerPackageRepository;
import com.fracs.repositories.IDeviceRepository;

import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.entities.ControlPoint;
import vn.edu.fpt.model.entities.ControlPointRule;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.requests.ControlPointRequest;
import vn.edu.fpt.model.responses.ApiResponse;

@ExtendWith(MockitoExtension.class)
class ControlPointServiceTest {

    @InjectMocks
    private ControlPointService controlPointService;

    @Mock
    private IControlPointRepository controlPointRepository;

    @Mock
    private ICustomerPackageRepository customerPackageRepository;

    @Mock
    private IDeviceRepository deviceRepository;

    @Mock
    private IControlPointRuleRepository controlPointRuleRepository;

    @Mock
    private AccessManagementClient accessManagementClient;

    @Mock
    private AccessControlClient accessControlClient;

    @Mock
    private UserServiceClient userServiceClient;

    @BeforeEach
    void setUp() {
        // Set up the secret key for encryption/decryption tests (16 bytes for AES)
        ReflectionTestUtils.setField(controlPointService, "secretKey", "mySecretKey12345"); // Exactly 16 chars
    }

    private ControlPointRequest getSampleRequest() {
        ControlPointRequest request = new ControlPointRequest();
        request.setName("Checkpoint A");
        request.setLocation("Location A");
        request.setDescription("Description A");
        request.setCustomerPackageID(1L);
        return request;
    }

    private CustomerPackage getSampleCustomerPackage() {
        CustomerPackage cp = new CustomerPackage();
        cp.setId(1);
        return cp;
    }

    private ControlPoint getSampleControlPoint() {
        ControlPoint cp = new ControlPoint();
        cp.setId(1);
        cp.setName("Checkpoint A");
        cp.setLocation("Location A");
        cp.setDescription("Description A");
        cp.setCustomerPackageID(getSampleCustomerPackage());
        cp.setCreatedAt(Instant.now());
        cp.setUpdatedAt(Instant.now());
        return cp;
    }

    private ControlPointRule getSampleControlPointRule() {
        ControlPointRule rule = new ControlPointRule();
        rule.setId(1);
        rule.setControlPointID(getSampleControlPoint());
        rule.setRuleType("24/7_ACCESS");
        rule.setRuleDetails("Default 24/7 access rule");
        rule.setIsActive(true);
        rule.setCreatedAt(Instant.now());
        rule.setUpdatedAt(Instant.now());
        return rule;
    }

    @Test
    void testEncryptPassword_success() throws Exception {
        String password = "testPassword";

        String encrypted = controlPointService.encryptPassword(password);

        assertNotNull(encrypted);
        assertNotEquals(password, encrypted);
        assertTrue(encrypted.length() > 0);
    }

    @Test
    void testDecryptPassword_success() throws Exception {
        String password = "testPassword";

        String encrypted = controlPointService.encryptPassword(password);
        String decrypted = controlPointService.decryptPassword(encrypted);

        assertEquals(password, decrypted);
    }

    @Test
    void testGetControlPointById_found() {
        ControlPoint controlPoint = getSampleControlPoint();
        when(controlPointRepository.findById(1)).thenReturn(Optional.of(controlPoint));

        Optional<ControlPointDTO> result = controlPointService.getControlPointById(1);

        assertTrue(result.isPresent());
        assertEquals("Checkpoint A", result.get().getName());
        assertEquals("Location A", result.get().getLocation());
        assertEquals("Description A", result.get().getDescription());
        assertEquals(1L, result.get().getId());
        assertEquals(1, result.get().getCustomerPackageID());
    }

    @Test
    void testGetControlPointById_notFound() {
        when(controlPointRepository.findById(999)).thenReturn(Optional.empty());

        Optional<ControlPointDTO> result = controlPointService.getControlPointById(999);

        assertFalse(result.isPresent());
    }

    @Test
    void testCreateControlPoint_success() {
        ControlPointRequest request = getSampleRequest();
        CustomerPackage customerPackage = getSampleCustomerPackage();
        ControlPoint savedControlPoint = getSampleControlPoint();

        when(customerPackageRepository.findById(1L)).thenReturn(Optional.of(customerPackage));
        when(controlPointRepository.existsByNameAndLocationAndCustomerPackageID_Id(
                "Checkpoint A", "Location A", 1L)).thenReturn(false);
        when(controlPointRepository.save(any(ControlPoint.class))).thenReturn(savedControlPoint);
        when(controlPointRuleRepository.save(any(ControlPointRule.class))).thenReturn(getSampleControlPointRule());

        ControlPointDTO result = controlPointService.createControlPoint(request);

        assertNotNull(result);
        assertEquals("Checkpoint A", result.getName());
        assertEquals("Location A", result.getLocation());
        assertEquals("Description A", result.getDescription());
        verify(controlPointRepository, times(2)).save(any(ControlPoint.class));
        verify(controlPointRuleRepository, times(1)).save(any(ControlPointRule.class));
    }

    @Test
    void testCreateControlPoint_customerPackageNotFound() {
        ControlPointRequest request = getSampleRequest();
        when(customerPackageRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> controlPointService.createControlPoint(request));

        assertEquals("Customer not found with id: 1", exception.getMessage());
        verify(controlPointRepository, never()).save(any(ControlPoint.class));
    }

    @Test
    void testCreateControlPoint_duplicateNameAndLocation() {
        ControlPointRequest request = getSampleRequest();
        CustomerPackage customerPackage = getSampleCustomerPackage();

        when(customerPackageRepository.findById(1L)).thenReturn(Optional.of(customerPackage));
        when(controlPointRepository.existsByNameAndLocationAndCustomerPackageID_Id(
                "Checkpoint A", "Location A", 1L)).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> controlPointService.createControlPoint(request));

        assertTrue(exception.getMessage()
                .contains("Control point with name 'Checkpoint A' and location 'Location A' already exists"));
        verify(controlPointRepository, never()).save(any(ControlPoint.class));
    }

    @Test
    void testUpdateControlPoint_success() {
        ControlPointRequest request = getSampleRequest();
        request.setName("Updated Checkpoint");
        ControlPoint existing = getSampleControlPoint();

        when(controlPointRepository.findById(1)).thenReturn(Optional.of(existing));
        when(controlPointRepository.existsByNameAndLocationAndCustomerPackageID_IdAndIdNot(
                "Updated Checkpoint", "Location A", 1L, 1)).thenReturn(false);
        when(controlPointRepository.save(any(ControlPoint.class))).thenAnswer(i -> i.getArgument(0));

        ControlPointDTO result = controlPointService.updateControlPoint(1, request);

        assertEquals("Updated Checkpoint", result.getName());
        assertEquals("Location A", result.getLocation());
        verify(controlPointRepository, times(1)).save(existing);
    }

    @Test
    void testUpdateControlPoint_notFound() {
        ControlPointRequest request = getSampleRequest();
        when(controlPointRepository.findById(999)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> controlPointService.updateControlPoint(999, request));

        assertEquals("ControlPoint not found with id: 999", exception.getMessage());
        verify(controlPointRepository, never()).save(any(ControlPoint.class));
    }

    @Test
    void testUpdateControlPoint_duplicateNameAndLocation() {
        ControlPointRequest request = getSampleRequest();
        ControlPoint existing = getSampleControlPoint();

        when(controlPointRepository.findById(1)).thenReturn(Optional.of(existing));
        when(controlPointRepository.existsByNameAndLocationAndCustomerPackageID_IdAndIdNot(
                "Checkpoint A", "Location A", 1L, 1)).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> controlPointService.updateControlPoint(1, request));

        assertTrue(exception.getMessage()
                .contains("Control point with name 'Checkpoint A' and location 'Location A' already exists"));
        verify(controlPointRepository, never()).save(any(ControlPoint.class));
    }

    @Test
    void testDeleteControlPoint_success() {
        ControlPoint existing = getSampleControlPoint();
        List<ControlPointRule> rules = Arrays.asList(getSampleControlPointRule());
        ApiResponse<String> scheduleDeleteResponse = new ApiResponse<>(true, "Success", "Deleted");
        ApiResponse<Void> accessDeleteResponse = new ApiResponse<>(true, "Success", null);

        when(controlPointRepository.findById(1)).thenReturn(Optional.of(existing));
        when(accessManagementClient.deleteAllSchedulesByControlPointId(1)).thenReturn(scheduleDeleteResponse);
        when(controlPointRuleRepository.findByControlPointID_Id(1)).thenReturn(rules);
        when(accessManagementClient.deleteRegisteredPersonAccessByRuleIds(Arrays.asList(1)))
                .thenReturn(accessDeleteResponse);
        when(accessControlClient.deleteAccessLogsByControlPointIds(Arrays.asList(1L)))
                .thenReturn(ResponseEntity.ok().build());

        controlPointService.deleteControlPoint(1);

        verify(controlPointRepository, times(1)).deleteById(1);
        verify(controlPointRuleRepository, times(1)).deleteById(1);
        verify(userServiceClient, times(1)).deleteLoginLogsByControlPointId(1);
    }

    @Test
    void testDeleteControlPoint_notFound() {
        when(controlPointRepository.findById(999)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> controlPointService.deleteControlPoint(999));

        assertEquals("ControlPoint not found with id: 999", exception.getMessage());
        verify(controlPointRepository, never()).deleteById(any());
    }

    @Test
    void testGetAllControlPointsPaged() {
        Pageable pageable = PageRequest.of(0, 10);
        List<ControlPoint> list = Arrays.asList(getSampleControlPoint());
        Page<ControlPoint> page = new PageImpl<>(list);

        when(controlPointRepository.findAll(pageable)).thenReturn(page);

        Page<ControlPointDTO> result = controlPointService.getAllControlPointsPaged(pageable);

        assertEquals(1, result.getContent().size());
        assertEquals("Checkpoint A", result.getContent().get(0).getName());
    }

    @Test
    void testGetControlPointsByCustomerIdPaged() {
        Pageable pageable = PageRequest.of(0, 10);
        List<ControlPoint> list = Arrays.asList(getSampleControlPoint());
        Page<ControlPoint> page = new PageImpl<>(list);

        when(controlPointRepository.findByCustomerID(1, pageable)).thenReturn(page);

        Page<ControlPointDTO> result = controlPointService.getControlPointsByCustomerIdPaged(1, pageable);

        assertEquals(1, result.getContent().size());
        assertEquals("Checkpoint A", result.getContent().get(0).getName());
    }

    @Test
    void testGetControlPointsByCustomerPackageIdPaged() {
        Pageable pageable = PageRequest.of(0, 10);
        List<ControlPoint> list = Arrays.asList(getSampleControlPoint());
        Page<ControlPoint> page = new PageImpl<>(list);

        when(controlPointRepository.findByCustomerPackageID_Id(1L, pageable)).thenReturn(page);

        Page<ControlPointDTO> result = controlPointService.getControlPointsByCustomerPackageIdPaged(1L, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Checkpoint A", result.getContent().get(0).getName());
    }

    @Test
    void testGetControlPointIdsByCustomerPackageId() {
        List<ControlPoint> list = Arrays.asList(getSampleControlPoint());
        Page<ControlPoint> page = new PageImpl<>(list);

        when(controlPointRepository.findByCustomerPackageID_Id(eq(1L), any(Pageable.class))).thenReturn(page);

        List<Long> result = controlPointService.getControlPointIdsByCustomerPackageId(1L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0));
    }

    @Test
    void testGetAllControlPointsByCustomerPackageId() {
        List<ControlPoint> list = Arrays.asList(getSampleControlPoint());
        Page<ControlPoint> page = new PageImpl<>(list);

        when(controlPointRepository.findByCustomerPackageID_Id(eq(1L), any(Pageable.class))).thenReturn(page);

        List<ControlPointDTO> result = controlPointService.getAllControlPointsByCustomerPackageId(1L);

        assertEquals(1, result.size());
        assertEquals("Checkpoint A", result.get(0).getName());
    }

    @Test
    void testIsControlPointBelongsToCustomerPackage_true() {
        ControlPoint controlPoint = getSampleControlPoint();
        when(controlPointRepository.findById(1)).thenReturn(Optional.of(controlPoint));

        boolean result = controlPointService.isControlPointBelongsToCustomerPackage(1, 1L);

        assertTrue(result);
    }

    @Test
    void testIsControlPointBelongsToCustomerPackage_false() {
        ControlPoint controlPoint = getSampleControlPoint();
        when(controlPointRepository.findById(1)).thenReturn(Optional.of(controlPoint));

        boolean result = controlPointService.isControlPointBelongsToCustomerPackage(1, 2L);

        assertFalse(result);
    }

    @Test
    void testIsControlPointBelongsToCustomerPackage_notFound() {
        when(controlPointRepository.findById(999)).thenReturn(Optional.empty());

        boolean result = controlPointService.isControlPointBelongsToCustomerPackage(999, 1L);

        assertFalse(result);
    }

    @Test
    void testIsControlPointBelongsToCustomerPackage_nullCustomerPackage() {
        ControlPoint controlPoint = getSampleControlPoint();
        controlPoint.setCustomerPackageID(null);
        when(controlPointRepository.findById(1)).thenReturn(Optional.of(controlPoint));

        boolean result = controlPointService.isControlPointBelongsToCustomerPackage(1, 1L);

        assertFalse(result);
    }

    @Test
    void testImportControlPoints_success() {
        ControlPointRequest request1 = getSampleRequest();
        ControlPointRequest request2 = getSampleRequest();
        request2.setName("Checkpoint B");
        List<ControlPointRequest> requests = Arrays.asList(request1, request2);

        CustomerPackage customerPackage = getSampleCustomerPackage();
        ControlPoint savedControlPoint = getSampleControlPoint();

        when(customerPackageRepository.findById(1L)).thenReturn(Optional.of(customerPackage));
        when(controlPointRepository.existsByNameAndLocationAndCustomerPackageID_Id(any(), any(), any()))
                .thenReturn(false);
        when(controlPointRepository.save(any(ControlPoint.class))).thenReturn(savedControlPoint);
        when(controlPointRuleRepository.save(any(ControlPointRule.class))).thenReturn(getSampleControlPointRule());

        List<ControlPointDTO> result = controlPointService.importControlPoints(requests);

        assertEquals(2, result.size());
        verify(controlPointRepository, times(4)).save(any(ControlPoint.class)); // 2 creates * 2 saves each
    }

    @Test
    void testImportControlPoints_partialFailure() {
        ControlPointRequest request1 = getSampleRequest();
        ControlPointRequest request2 = getSampleRequest();
        request2.setCustomerPackageID(999L); // This will fail
        List<ControlPointRequest> requests = Arrays.asList(request1, request2);

        CustomerPackage customerPackage = getSampleCustomerPackage();
        ControlPoint savedControlPoint = getSampleControlPoint();

        when(customerPackageRepository.findById(1L)).thenReturn(Optional.of(customerPackage));
        when(customerPackageRepository.findById(999L)).thenReturn(Optional.empty());
        when(controlPointRepository.existsByNameAndLocationAndCustomerPackageID_Id(any(), any(), eq(1L)))
                .thenReturn(false);
        when(controlPointRepository.save(any(ControlPoint.class))).thenReturn(savedControlPoint);
        when(controlPointRuleRepository.save(any(ControlPointRule.class))).thenReturn(getSampleControlPointRule());

        List<ControlPointDTO> result = controlPointService.importControlPoints(requests);

        assertEquals(1, result.size()); // Only one should succeed
        verify(controlPointRepository, times(2)).save(any(ControlPoint.class)); // Only first request
    }

    @Test
    void testGetControlPointsByCustomerPackageId() {
        List<ControlPoint> list = Arrays.asList(getSampleControlPoint());
        Page<ControlPoint> page = new PageImpl<>(list);

        when(controlPointRepository.findByCustomerPackageID_Id(eq(1L), any(Pageable.class))).thenReturn(page);

        List<ControlPointDTO> result = controlPointService.getControlPointsByCustomerPackageId(1L);

        assertEquals(1, result.size());
        assertEquals("Checkpoint A", result.get(0).getName());
    }

    @Test
    void testSearchControlPointsByName() {
        Pageable pageable = PageRequest.of(0, 10);
        List<ControlPoint> list = Arrays.asList(getSampleControlPoint());
        Page<ControlPoint> page = new PageImpl<>(list);

        when(controlPointRepository.findByNameContainingIgnoreCase("checkpoint", pageable)).thenReturn(page);

        Page<ControlPointDTO> result = controlPointService.searchControlPointsByName("checkpoint", pageable);

        assertEquals(1, result.getContent().size());
        assertEquals("Checkpoint A", result.getContent().get(0).getName());
    }

    @Test
    void testSearchControlPointsByNameAndCustomerPackageId() {
        Pageable pageable = PageRequest.of(0, 10);
        List<ControlPoint> list = Arrays.asList(getSampleControlPoint());
        Page<ControlPoint> page = new PageImpl<>(list);

        when(controlPointRepository.findByCustomerPackageIdAndNameContainingIgnoreCase(1L, "checkpoint", pageable))
                .thenReturn(page);

        Page<ControlPointDTO> result = controlPointService.searchControlPointsByNameAndCustomerPackageId("checkpoint",
                1L, pageable);

        assertEquals(1, result.getContent().size());
        assertEquals("Checkpoint A", result.getContent().get(0).getName());
    }

    @Test
    void testSearchControlPointsByNameAndCustomerId() {
        Pageable pageable = PageRequest.of(0, 10);
        List<ControlPoint> list = Arrays.asList(getSampleControlPoint());
        Page<ControlPoint> page = new PageImpl<>(list);

        when(controlPointRepository.findByCustomerIdAndNameContainingIgnoreCase(1, "checkpoint", pageable))
                .thenReturn(page);

        Page<ControlPointDTO> result = controlPointService.searchControlPointsByNameAndCustomerId("checkpoint", 1,
                pageable);

        assertEquals(1, result.getContent().size());
        assertEquals("Checkpoint A", result.getContent().get(0).getName());
    }

    @Test
    void testGetControlPointsByIds() {
        List<Integer> ids = Arrays.asList(1, 2);
        List<ControlPoint> list = Arrays.asList(getSampleControlPoint());

        when(controlPointRepository.findAllById(ids)).thenReturn(list);

        List<ControlPointDTO> result = controlPointService.getControlPointsByIds(ids);

        assertEquals(1, result.size());
        assertEquals("Checkpoint A", result.get(0).getName());
    }

    @Test
    void testGetControlPointsByIds_emptyList() {
        List<ControlPointDTO> result = controlPointService.getControlPointsByIds(Arrays.asList());

        assertTrue(result.isEmpty());
        verify(controlPointRepository, never()).findAllById(any());
    }

    @Test
    void testGetControlPointsByIds_nullList() {
        List<ControlPointDTO> result = controlPointService.getControlPointsByIds(null);

        assertTrue(result.isEmpty());
        verify(controlPointRepository, never()).findAllById(any());
    }

    @Test
    void testDeleteAllControlPointsByCustomerPackageId() {
        List<ControlPoint> controlPoints = Arrays.asList(getSampleControlPoint());
        List<Integer> controlPointIds = Arrays.asList(1);

        when(controlPointRepository.findByCustomerPackageID_Id(1)).thenReturn(controlPoints);

        controlPointService.deleteAllControlPointsByCustomerPackageId(1L);

        verify(controlPointRuleRepository, times(1)).deleteByControlPointIDIdIn(controlPointIds);
        verify(controlPointRepository, times(1)).deleteByCustomerPackageID_Id(1L);
    }

    @Test
    void testDeleteAllControlPointsByCustomerPackageId_emptyList() {
        when(controlPointRepository.findByCustomerPackageID_Id(1)).thenReturn(Arrays.asList());

        controlPointService.deleteAllControlPointsByCustomerPackageId(1L);

        verify(controlPointRuleRepository, never()).deleteByControlPointIDIdIn(any());
        verify(controlPointRepository, never()).deleteByCustomerPackageID_Id(any());
    }
}