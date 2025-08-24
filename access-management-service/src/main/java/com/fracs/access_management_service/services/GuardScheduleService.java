package com.fracs.access_management_service.services;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import com.fracs.access_management_service.commons.enums.ErrorCode;
import com.fracs.access_management_service.repositories.IRegisteredPersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.access_management_service.repositories.IGuardFullAccessRepository;
import com.fracs.access_management_service.repositories.IGuardScheduleRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.dtos.GuardScheduleDTO;
import vn.edu.fpt.model.dtos.RegisteredPersonDTO;
import vn.edu.fpt.model.entities.ControlPoint;
import vn.edu.fpt.model.entities.GuardFullAccess;
import vn.edu.fpt.model.entities.GuardSchedules;
import vn.edu.fpt.model.entities.RegisteredPerson;
import vn.edu.fpt.model.requests.GuardScheduleRequest;
import vn.edu.fpt.model.responses.ErrorResponse;

@Service
@Transactional
@Slf4j
public class GuardScheduleService implements IGuardScheduleService {

    @Autowired
    private IGuardScheduleRepository guardScheduleRepository;

    @Autowired
    private IGuardFullAccessRepository guardFullAccessRepository;

    @Autowired
    private IRegisteredPersonRepository registeredPersonRepository;

    @Autowired
    private ControlPointService controlPointService;

    @Autowired
    private ICustomerPackageService customerPackageService;

    @Override
    public List<GuardScheduleDTO> createGuardSchedule(GuardScheduleRequest request) {
        // Validate CustomerPackage first
        Optional<RegisteredPerson> registeredPersonOpt = registeredPersonRepository
                .findByIdAndIsRegisteredTrue(request.getGuardId().longValue());
        if (registeredPersonOpt.isEmpty()) {
            log.warn("Registered person not found for Guard ID: {}", request.getGuardId());
            throw new RuntimeException("Registered person not found for the provided Guard ID.");
        }

        RegisteredPerson registeredPerson = registeredPersonOpt.get();
        Long customerPackageId = registeredPerson.getCustomerPackageID().getId().longValue();
        if (customerPackageId == null) {
            log.warn("Customer package ID is null for Guard ID: {}", request.getGuardId());
            throw new RuntimeException("Customer package ID is missing for the registered person.");
        }

        boolean isValidPackage = customerPackageService.validateCustomerPackage(customerPackageId);
        if (!isValidPackage) {
            log.warn("Customer package validation failed for ID: {}", customerPackageId);
            throw new RuntimeException(
                    "Customer package is not valid or not found. Please ensure the package is active and accessible.");
        }

        // Validate request format
        if (!request.isSimpleSchedule() && !request.isDetailedSchedule()) {
            throw new RuntimeException(
                    "Invalid request format. Either provide (daysOfWeek, startTime, endTime) for simple schedule or daySchedules for detailed schedule");
        }

        if (request.isSimpleSchedule() && request.isDetailedSchedule()) {
            throw new RuntimeException(
                    "Cannot provide both simple and detailed schedule formats. Choose one format only");
        }

        // Validate guard exists
        RegisteredPerson guard = registeredPersonRepository.findById(request.getGuardId())
                .orElseThrow(() -> new RuntimeException("Guard not found with ID: " + request.getGuardId()));

        // Validate control point exists
        ControlPointDTO controlPoint = controlPointService.getControlPointById(request.getControlPointId());
        if (controlPoint == null) {
            throw new RuntimeException("Control point not found with ID: " + request.getControlPointId());
        }

        // Validate effective dates
        if (request.getEffectiveTo() != null && request.getEffectiveFrom().isAfter(request.getEffectiveTo())) {
            throw new RuntimeException("Effective from date cannot be after effective to date");
        }

        List<GuardSchedules> schedules = new ArrayList<>();
        Instant now = Instant.now();

        if (request.isSimpleSchedule()) {
            // Handle simple schedule format (original behavior)
            schedules = createSimpleSchedule(request, guard, now);
        } else {
            // Handle detailed schedule format (new behavior)
            schedules = createDetailedSchedule(request, guard, now);
        }

        List<GuardSchedules> savedSchedules = guardScheduleRepository.saveAll(schedules);
        return savedSchedules.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private List<GuardSchedules> createSimpleSchedule(GuardScheduleRequest request, RegisteredPerson guard,
            Instant now) {
        // Validate time logic
        if (request.getStartTime().isAfter(request.getEndTime())) {
            throw new RuntimeException("Start time cannot be after end time");
        }

        List<GuardSchedules> schedules = new ArrayList<>();

        for (String dayOfWeek : request.getDaysOfWeek()) {
            // Check for ANY schedule conflicts
            boolean hasConflict = guardScheduleRepository.hasAnyScheduleConflictForGuard(
                    request.getGuardId(),
                    dayOfWeek,
                    request.getStartTime(),
                    request.getEndTime(),
                    request.getEffectiveFrom(),
                    request.getEffectiveTo());

            if (hasConflict) {
                throw new RuntimeException("Schedule conflict detected: Guard " + request.getGuardId() +
                        " already has a schedule on " + dayOfWeek + " between " + request.getStartTime() +
                        " and " + request.getEndTime() + ". A guard can only be at one control point at a time.");
            }

            GuardSchedules schedule = GuardSchedules.builder()
                    .guardId(guard)
                    .controlPointId(ControlPoint.builder().id(request.getControlPointId()).build())
                    .dayOfWeek(dayOfWeek)
                    .startTime(request.getStartTime())
                    .endTime(request.getEndTime())
                    .effectiveFrom(request.getEffectiveFrom())
                    .effectiveTo(request.getEffectiveTo())
                    .createdAt(now)
                    .updatedAt(now)
                    .build();

            schedules.add(schedule);
        }

        return schedules;
    }

    private List<GuardSchedules> createDetailedSchedule(GuardScheduleRequest request, RegisteredPerson guard,
            Instant now) {
        List<GuardSchedules> schedules = new ArrayList<>();

        for (var daySchedule : request.getDaySchedules()) {
            // Validate time logic for each day
            if (daySchedule.getStartTime().isAfter(daySchedule.getEndTime())) {
                throw new RuntimeException("Start time cannot be after end time for " + daySchedule.getDayOfWeek());
            }

            // Check for ANY schedule conflicts
            boolean hasConflict = guardScheduleRepository.hasAnyScheduleConflictForGuard(
                    request.getGuardId(),
                    daySchedule.getDayOfWeek(),
                    daySchedule.getStartTime(),
                    daySchedule.getEndTime(),
                    request.getEffectiveFrom(),
                    request.getEffectiveTo());

            if (hasConflict) {
                throw new RuntimeException("Schedule conflict detected: Guard " + request.getGuardId() +
                        " already has a schedule on " + daySchedule.getDayOfWeek() + " between "
                        + daySchedule.getStartTime() +
                        " and " + daySchedule.getEndTime() + ". A guard can only be at one control point at a time.");
            }

            GuardSchedules schedule = GuardSchedules.builder()
                    .guardId(guard)
                    .controlPointId(ControlPoint.builder().id(request.getControlPointId()).build())
                    .dayOfWeek(daySchedule.getDayOfWeek())
                    .startTime(daySchedule.getStartTime())
                    .endTime(daySchedule.getEndTime())
                    .effectiveFrom(request.getEffectiveFrom())
                    .effectiveTo(request.getEffectiveTo())
                    .createdAt(now)
                    .updatedAt(now)
                    .build();

            schedules.add(schedule);
        }

        return schedules;
    }

    @Override
    public GuardScheduleDTO updateGuardSchedule(UUID scheduleId, GuardScheduleRequest request) {
        // Validate CustomerPackage first
        Optional<RegisteredPerson> registeredPersonOpt = registeredPersonRepository
                .findByIdAndIsRegisteredTrue(request.getGuardId().longValue());
        if (registeredPersonOpt.isEmpty()) {
            log.warn("Registered person not found for Guard ID: {}", request.getGuardId());
            throw new RuntimeException("Registered person not found for the provided Guard ID.");
        }

        RegisteredPerson registeredPerson = registeredPersonOpt.get();
        Long customerPackageId = registeredPerson.getCustomerPackageID().getId().longValue();
        if (customerPackageId == null) {
            log.warn("Customer package ID is null for Guard ID: {}", request.getGuardId());
            throw new RuntimeException("Customer package ID is missing for the registered person.");
        }

        boolean isValidPackage = customerPackageService.validateCustomerPackage(customerPackageId);
        if (!isValidPackage) {
            log.warn("Customer package validation failed for ID: {}", customerPackageId);
            throw new RuntimeException(
                    "Customer package is not valid or not found. Please ensure the package is active and accessible.");
        }

        GuardSchedules existingSchedule = guardScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Schedule not found with ID: " + scheduleId));

        // Validate guard exists
        RegisteredPerson guard = registeredPersonRepository.findById(request.getGuardId())
                .orElseThrow(() -> new RuntimeException("Guard not found with ID: " + request.getGuardId()));

        // Validate control point exists
        ControlPointDTO controlPoint = controlPointService.getControlPointById(request.getControlPointId());
        if (controlPoint == null) {
            throw new RuntimeException("Control point not found with ID: " + request.getControlPointId());
        }

        // Update fields
        existingSchedule.setGuardId(guard);
        existingSchedule.setControlPointId(ControlPoint.builder().id(request.getControlPointId()).build());
        if (request.getDaysOfWeek() != null && !request.getDaysOfWeek().isEmpty()) {
            existingSchedule.setDayOfWeek(request.getDaysOfWeek().get(0)); // Take first day for single update
        }
        existingSchedule.setStartTime(request.getStartTime());
        existingSchedule.setEndTime(request.getEndTime());
        existingSchedule.setEffectiveFrom(request.getEffectiveFrom());
        existingSchedule.setEffectiveTo(request.getEffectiveTo());
        existingSchedule.setUpdatedAt(Instant.now());

        GuardSchedules savedSchedule = guardScheduleRepository.save(existingSchedule);
        return convertToDTO(savedSchedule);
    }

    @Override
    public void deleteGuardSchedule(UUID scheduleId) {
        if (!guardScheduleRepository.existsById(scheduleId)) {
            throw new RuntimeException("Schedule not found with ID: " + scheduleId);
        }
        guardScheduleRepository.deleteById(scheduleId);
    }

    @Override
    @Transactional
    public void deleteAllSchedulesByGuardId(Integer guardId) {
        // Validate guard exists
        if (!registeredPersonRepository.existsById(guardId)) {
            throw new RuntimeException("Guard not found with ID: " + guardId);
        }

        // Check if guard has any schedules
        List<GuardSchedules> existingSchedules = guardScheduleRepository.findByGuardId(guardId);
        if (existingSchedules.isEmpty()) {
            // Don't throw exception, just log info - this is normal for non-guards
            log.info("No schedules found for person with ID: {} (not a guard or no schedules)", guardId);
            return;
        }

        // Delete all schedules for the guard
        guardScheduleRepository.deleteAllByGuardId(guardId);
        log.info("Deleted {} schedules for guard with ID: {}", existingSchedules.size(), guardId);
    }

    @Override
    @Transactional
    public void deleteAllSchedulesByControlPointId(Integer controlPointId) {
        // Validate control point exists
        ControlPointDTO controlPoint = controlPointService.getControlPointById(controlPointId);
        if (controlPoint == null) {
            throw new RuntimeException("Control point not found with ID: " + controlPointId);
        }

        // Check if control point has any schedules
        List<GuardSchedules> existingSchedules = guardScheduleRepository.findByControlPointId(controlPointId);
        if (existingSchedules.isEmpty()) {
            log.info("No schedules found for control point with ID: {}", controlPointId);
            return;
        }

        // Delete all schedules for the control point
        guardScheduleRepository.deleteAllByControlPointId(controlPointId);
        log.info("Deleted {} schedules for control point with ID: {}", existingSchedules.size(), controlPointId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GuardScheduleDTO> getScheduleById(UUID scheduleId) {
        return guardScheduleRepository.findById(scheduleId)
                .map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuardScheduleDTO> getSchedulesByGuardId(Integer guardId) {
        List<GuardSchedules> schedules = guardScheduleRepository.findByGuardId(guardId);
        return schedules.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuardScheduleDTO> getSchedulesByControlPointId(Integer controlPointId) {
        List<GuardSchedules> schedules = guardScheduleRepository.findByControlPointId(controlPointId);
        return schedules.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GuardScheduleDTO> getSchedulesWithFilters(Integer guardId, Integer controlPointId, Pageable pageable) {
        Page<GuardSchedules> schedules = guardScheduleRepository.findSchedulesWithFilters(guardId, controlPointId,
                pageable);
        return schedules.map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkGuardAccessAtCurrentTime(Integer guardId, Integer controlPointId) {
        LocalDate currentDate = LocalDate.now();
        LocalTime currentTime = LocalTime.now();
        String currentDayOfWeek = DayOfWeek.from(currentDate).name().substring(0, 3); // MON, TUE, etc.

        Optional<GuardSchedules> activeSchedule = guardScheduleRepository.findActiveScheduleForGuardAtControlPoint(
                guardId, controlPointId, currentDayOfWeek, currentTime, currentDate);

        return activeSchedule.isPresent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuardScheduleDTO> getCurrentActiveSchedulesForGuard(Integer guardId) {

        LocalDate currentDate = LocalDate.now();
        LocalTime currentTime = LocalTime.now();
        String currentDayOfWeek = DayOfWeek.from(currentDate).name().substring(0, 3); // MON, TUE, etc.

        List<GuardSchedules> activeSchedules = guardScheduleRepository.findCurrentActiveSchedulesForGuard(
                guardId, currentDayOfWeek, currentTime, currentDate);

        if (activeSchedules != null && !activeSchedules.isEmpty()) {
            log.info("Active schedules details:");
            for (int i = 0; i < activeSchedules.size(); i++) {
                GuardSchedules schedule = activeSchedules.get(i);
                log.info(
                        "  Schedule {}: ID={}, ControlPointId={}, DayOfWeek={}, StartTime={}, EndTime={}, EffectiveFrom={}, EffectiveTo={}",
                        i + 1, schedule.getId(),
                        schedule.getControlPointId() != null ? schedule.getControlPointId().getId() : "null",
                        schedule.getDayOfWeek(), schedule.getStartTime(), schedule.getEndTime(),
                        schedule.getEffectiveFrom(), schedule.getEffectiveTo());
            }
        } else {
            log.warn("No active schedules found for guard {} at {} on {} ({})", guardId, currentTime, currentDate,
                    currentDayOfWeek);
        }

        // Vì một bảo vệ chỉ có thể ở một control point tại một thời điểm,
        // danh sách này sẽ có tối đa 1 phần tử
        List<GuardScheduleDTO> result = activeSchedules.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        log.info("Final result - Returning {} DTOs", result.size());

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public GuardScheduleDTO getCurrentControlPointForGuard(Integer guardId) {
        // Chỉ trả về lịch trình thực tế, không bao gồm full access
        List<GuardScheduleDTO> activeSchedules = getCurrentActiveSchedulesForGuard(guardId);

        GuardScheduleDTO result = activeSchedules.isEmpty() ? null : activeSchedules.get(0);

        if (result != null) {
            log.info("SUCCESS - Found current control point: {} for guard: {}", result.getControlPointId(), guardId);
        } else {
            log.warn("No current control point found for guard: {}", guardId);
        }
        return result;
    }

    private GuardScheduleDTO convertToDTO(GuardSchedules schedule) {
        GuardScheduleDTO dto = new GuardScheduleDTO();
        dto.setId(schedule.getId());
        dto.setGuardId(schedule.getGuardId().getId());
        dto.setGuardName(schedule.getGuardId().getFullName());

        // For now, we'll get control point info via service call
        // In a real scenario, you might want to optimize this with JOIN queries
        if (schedule.getControlPointId() != null) {
            try {
                ControlPointDTO controlPoint = controlPointService.getControlPointById(
                        schedule.getControlPointId().getId());
                if (controlPoint != null) {
                    dto.setControlPointId(controlPoint.getId().intValue());
                    dto.setControlPointName(controlPoint.getName());
                }
            } catch (Exception e) {
                // Handle gracefully - control point might not exist
                dto.setControlPointId(schedule.getControlPointId().getId());
                dto.setControlPointName("Unknown");
            }
        }

        dto.setDayOfWeek(schedule.getDayOfWeek());
        dto.setStartTime(schedule.getStartTime());
        dto.setEndTime(schedule.getEndTime());
        dto.setEffectiveFrom(schedule.getEffectiveFrom());
        dto.setEffectiveTo(schedule.getEffectiveTo());

        return dto;
    }

    @Override
    public List<GuardScheduleDTO> getWeeklySchedulesByControlPoint(Integer controlPointId) {
        // Validate control point exists
        ControlPointDTO controlPoint = controlPointService.getControlPointById(controlPointId);
        if (controlPoint == null) {
            throw new RuntimeException("Control point not found with ID: " + controlPointId);
        }

        List<GuardSchedules> schedules = guardScheduleRepository.findWeeklySchedulesByControlPoint(controlPointId);
        return schedules.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuardScheduleDTO> getSchedulesByGuardIdWithFilters(Integer guardId, String search,
            Integer controlPointId, String dayOfWeek, String effectiveFrom, String effectiveTo) {

        // Chỉ trả về lịch trình thực tế, không bao gồm thông tin full access
        List<GuardSchedules> schedules = guardScheduleRepository.findByGuardId(guardId);
        return filterAndSearchSchedules(schedules, search, controlPointId, dayOfWeek, effectiveFrom, effectiveTo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuardScheduleDTO> getSchedulesByControlPointIdWithFilters(Integer controlPointId, String search,
            Integer guardId, String dayOfWeek, String effectiveFrom, String effectiveTo) {
        List<GuardSchedules> schedules = guardScheduleRepository.findByControlPointId(controlPointId);
        return filterAndSearchSchedules(schedules, search, guardId, dayOfWeek, effectiveFrom, effectiveTo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuardScheduleDTO> getSchedulesWithFilters(String search, Integer guardId, Integer controlPointId,
            String dayOfWeek, String effectiveFrom, String effectiveTo) {
        List<GuardSchedules> schedules = guardScheduleRepository.findAll();
        return filterAndSearchSchedules(schedules, search, guardId, controlPointId, dayOfWeek, effectiveFrom,
                effectiveTo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuardScheduleDTO> getCurrentActiveSchedulesForGuardWithFilters(Integer guardId, String search,
            Integer controlPointId) {
        List<GuardScheduleDTO> activeSchedules = getCurrentActiveSchedulesForGuard(guardId);

        if (search != null && !search.trim().isEmpty()) {
            String searchLower = search.toLowerCase().trim();
            activeSchedules = activeSchedules.stream()
                    .filter(schedule -> (schedule.getGuardName() != null
                            && schedule.getGuardName().toLowerCase().contains(searchLower)) ||
                            (schedule.getControlPointName() != null
                                    && schedule.getControlPointName().toLowerCase().contains(searchLower))
                            ||
                            (schedule.getDayOfWeek() != null
                                    && schedule.getDayOfWeek().toLowerCase().contains(searchLower)))
                    .collect(Collectors.toList());
        }

        if (controlPointId != null) {
            activeSchedules = activeSchedules.stream()
                    .filter(schedule -> schedule.getControlPointId().equals(controlPointId))
                    .collect(Collectors.toList());
        }

        return activeSchedules;
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuardScheduleDTO> getWeeklySchedulesByControlPointWithFilters(Integer controlPointId, String search,
            Integer guardId, String dayOfWeek) {
        List<GuardSchedules> schedules = guardScheduleRepository.findWeeklySchedulesByControlPoint(controlPointId);
        return filterAndSearchSchedules(schedules, search, guardId, null, dayOfWeek, null, null);
    }

    private List<GuardScheduleDTO> filterAndSearchSchedules(List<GuardSchedules> schedules, String search,
            Integer guardIdFilter, String dayOfWeek, String effectiveFrom, String effectiveTo) {
        return filterAndSearchSchedules(schedules, search, guardIdFilter, null, dayOfWeek, effectiveFrom, effectiveTo);
    }

    private List<GuardScheduleDTO> filterAndSearchSchedules(List<GuardSchedules> schedules, String search,
            Integer guardIdFilter, Integer controlPointIdFilter, String dayOfWeek, String effectiveFrom,
            String effectiveTo) {

        List<GuardScheduleDTO> dtoList = schedules.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        // Apply search filter
        if (search != null && !search.trim().isEmpty()) {
            String searchLower = search.toLowerCase().trim();
            dtoList = dtoList.stream()
                    .filter(schedule -> (schedule.getGuardName() != null
                            && schedule.getGuardName().toLowerCase().contains(searchLower)) ||
                            (schedule.getControlPointName() != null
                                    && schedule.getControlPointName().toLowerCase().contains(searchLower))
                            ||
                            (schedule.getDayOfWeek() != null
                                    && schedule.getDayOfWeek().toLowerCase().contains(searchLower)))
                    .collect(Collectors.toList());
        }

        // Apply guard ID filter
        if (guardIdFilter != null) {
            dtoList = dtoList.stream()
                    .filter(schedule -> schedule.getGuardId().equals(guardIdFilter))
                    .collect(Collectors.toList());
        }

        // Apply control point ID filter
        if (controlPointIdFilter != null) {
            dtoList = dtoList.stream()
                    .filter(schedule -> schedule.getControlPointId().equals(controlPointIdFilter))
                    .collect(Collectors.toList());
        }

        // Apply day of week filter
        if (dayOfWeek != null && !dayOfWeek.trim().isEmpty()) {
            dtoList = dtoList.stream()
                    .filter(schedule -> schedule.getDayOfWeek() != null &&
                            schedule.getDayOfWeek().equalsIgnoreCase(dayOfWeek.trim()))
                    .collect(Collectors.toList());
        }

        // Apply effective date range filter
        // Filter schedules that are active within the specified date range
        LocalDate filterFromDate = null;
        LocalDate filterToDate = null;

        // Parse effectiveFrom - if null, use current date
        if (effectiveFrom != null && !effectiveFrom.trim().isEmpty()) {
            try {
                filterFromDate = LocalDate.parse(effectiveFrom);
            } catch (Exception e) {
                // If date parsing fails, ignore this filter
            }
        } else {
            // If effectiveFrom is null, use current date as default
            filterFromDate = LocalDate.now();
        }

        // Parse effectiveTo - if null, no upper limit
        if (effectiveTo != null && !effectiveTo.trim().isEmpty()) {
            try {
                filterToDate = LocalDate.parse(effectiveTo);
            } catch (Exception e) {
                // If date parsing fails, ignore this filter
            }
        }

        // Apply the date range filter if we have at least a from date
        if (filterFromDate != null) {
            final LocalDate finalFromDate = filterFromDate;
            final LocalDate finalToDate = filterToDate;

            dtoList = dtoList.stream()
                    .filter(schedule -> {
                        LocalDate scheduleFrom = schedule.getEffectiveFrom();
                        LocalDate scheduleTo = schedule.getEffectiveTo();

                        // Schedule's effective from date (required)
                        if (scheduleFrom == null) {
                            return false; // Invalid schedule without start date
                        }

                        // Check if schedule is active within the filter date range
                        // Schedule is active if:
                        // 1. Schedule starts before or on the filter end date (if filter end date
                        // exists)
                        // 2. Schedule ends after or on the filter start date (or has no end date)

                        boolean startsBeforeFilterEnd = (finalToDate == null) || !scheduleFrom.isAfter(finalToDate);
                        boolean endsAfterFilterStart = (scheduleTo == null) || !scheduleTo.isBefore(finalFromDate);

                        return startsBeforeFilterEnd && endsAfterFilterStart;
                    })
                    .collect(Collectors.toList());
        }

        return dtoList;
    }

    // ===== FULL ACCESS METHODS IMPLEMENTATION =====

    @Override
    public String grantFullAccess(vn.edu.fpt.model.requests.GuardFullAccessRequest request) {
        try {
            // Validate CustomerPackage first
            Optional<RegisteredPerson> registeredPersonOpt = registeredPersonRepository
                    .findByIdAndIsRegisteredTrue(request.getGuardId().longValue());
            if (registeredPersonOpt.isEmpty()) {
                log.warn("Registered person not found for Guard ID: {}", request.getGuardId());
                throw new RuntimeException("Registered person not found for the provided Guard ID.");
            }

            RegisteredPerson registeredPerson = registeredPersonOpt.get();
            Long customerPackageId = registeredPerson.getCustomerPackageID().getId().longValue();
            if (customerPackageId == null) {
                log.warn("Customer package ID is null for Guard ID: {}", request.getGuardId());
                throw new RuntimeException("Customer package ID is missing for the registered person.");
            }

            boolean isValidPackage = customerPackageService.validateCustomerPackage(customerPackageId);
            if (!isValidPackage) {
                log.warn("Customer package validation failed for ID: {}", customerPackageId);
                throw new RuntimeException(
                        "Customer package is not valid or not found. Please ensure the package is active and accessible.");
            }

            // Validate guard exists
            RegisteredPerson guard = registeredPersonRepository.findById(request.getGuardId())
                    .orElseThrow(() -> new RuntimeException("Guard not found with ID: " + request.getGuardId()));

            // Check if guard already has active full access
            Optional<GuardFullAccess> existingAccess = guardFullAccessRepository
                    .findActiveFullAccessByGuardAndCustomerPackage(request.getGuardId(),
                            request.getCustomerPackageId());

            if (existingAccess.isPresent()) {
                return "Guard already has active full access for customer package " + request.getCustomerPackageId();
            }

            // Create new full access record
            GuardFullAccess fullAccess = GuardFullAccess.builder()
                    .guardId(guard)
                    .customerPackageId(request.getCustomerPackageId())
                    .effectiveFrom(request.getEffectiveFrom() != null ? request.getEffectiveFrom() : LocalDate.now())
                    .effectiveTo(request.getEffectiveTo())
                    .isActive(true)
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build();

            guardFullAccessRepository.save(fullAccess);

            return "Full access granted for guard " + request.getGuardId() +
                    " in customer package " + request.getCustomerPackageId();
        } catch (Exception e) {
            log.error("Error granting full access: {}", e.getMessage());
            throw new RuntimeException("Failed to grant full access: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public String revokeFullAccess(Integer guardId, Integer customerPackageId) {
        try {
            // Validate CustomerPackage first
            boolean isValidPackage = customerPackageService.validateCustomerPackage(customerPackageId.longValue());

            if (!isValidPackage) {
                log.warn("Customer package validation failed for ID: {}", customerPackageId);
                throw new RuntimeException(
                        "Customer package is not valid or not found. Please ensure the package is active and accessible.");
            }

            // Check if guard has active full access
            Optional<GuardFullAccess> existingAccess = guardFullAccessRepository
                    .findActiveFullAccessByGuardAndCustomerPackage(guardId, customerPackageId);

            if (existingAccess.isEmpty()) {
                return "Guard does not have active full access for customer package " + customerPackageId;
            }

            // Deactivate the full access
            guardFullAccessRepository.deactivateFullAccessByGuardAndCustomerPackage(guardId, customerPackageId);

            return "Full access revoked for guard " + guardId +
                    " in customer package " + customerPackageId;
        } catch (Exception e) {
            log.error("Error revoking full access: {}", e.getMessage());
            throw new RuntimeException("Failed to revoke full access: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void revokeAllFullAccess(Integer guardId) {
        try {
            // Check if guard exists
            if (!registeredPersonRepository.existsById(guardId)) {
                throw new RuntimeException("Guard not found with ID: " + guardId);
            }

            // Get all active full access permissions
            List<GuardFullAccess> fullAccessList = guardFullAccessRepository.findActiveFullAccessByGuardId(guardId);
            if (fullAccessList.isEmpty()) {
                log.info("No active full access permissions found for guard with ID: {}", guardId);
                return;
            }

            // Deactivate all full access permissions
            guardFullAccessRepository.deactivateAllFullAccessByGuardId(guardId);
            log.info("Deactivated {} full access permissions for guard with ID: {}", fullAccessList.size(), guardId);
        } catch (Exception e) {
            log.error("Error revoking all full access for guard {}: {}", guardId, e.getMessage());
            throw new RuntimeException("Failed to revoke all full access: " + e.getMessage());
        }
    }

    @Override
    public boolean hasActiveFullAccess(Integer guardId, Integer customerPackageId) {
        return guardFullAccessRepository.hasActiveFullAccess(guardId, customerPackageId, LocalDate.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<vn.edu.fpt.model.dtos.GuardFullAccessDTO> getGuardFullAccess(Integer guardId) {

        List<GuardFullAccess> fullAccessList = guardFullAccessRepository.findActiveFullAccessByGuardId(guardId);

        if (fullAccessList != null && !fullAccessList.isEmpty()) {
            for (int i = 0; i < fullAccessList.size(); i++) {
                GuardFullAccess fa = fullAccessList.get(i);
                log.info(
                        "  FullAccess {}: GuardId={}, CustomerPackageId={}, EffectiveFrom={}, EffectiveTo={}, IsActive={}",
                        i + 1, fa.getGuardId().getId(), fa.getCustomerPackageId(),
                        fa.getEffectiveFrom(), fa.getEffectiveTo(), fa.getIsActive());
            }
        } else {
            log.info("No full access permissions found for guard: {}", guardId);
        }

        List<vn.edu.fpt.model.dtos.GuardFullAccessDTO> result = fullAccessList.stream()
                .map(this::convertToFullAccessDTO)
                .collect(Collectors.toList());

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public vn.edu.fpt.model.responses.GuardScheduleResponse getGuardCompleteScheduleInfo(Integer guardId, String search,
            Integer controlPointId, String dayOfWeek, String effectiveFrom, String effectiveTo) {

        // Lấy lịch trình thực tế
        List<GuardScheduleDTO> schedules = getSchedulesByGuardIdWithFilters(guardId, search,
                controlPointId, dayOfWeek, effectiveFrom, effectiveTo);

        // Lấy full access permissions
        List<vn.edu.fpt.model.dtos.GuardFullAccessDTO> fullAccessPermissions = getGuardFullAccess(guardId);

        // Áp dụng filter cho full access permissions nếu cần
        if (effectiveFrom != null || effectiveTo != null) {
            fullAccessPermissions = fullAccessPermissions.stream()
                    .filter(fa -> {
                        if (effectiveFrom != null) {
                            LocalDate fromDate = LocalDate.parse(effectiveFrom);
                            if (fa.getEffectiveTo() != null && fa.getEffectiveTo().isBefore(fromDate)) {
                                return false;
                            }
                        }
                        if (effectiveTo != null) {
                            LocalDate toDate = LocalDate.parse(effectiveTo);
                            if (fa.getEffectiveFrom() != null && fa.getEffectiveFrom().isAfter(toDate)) {
                                return false;
                            }
                        }
                        return true;
                    })
                    .collect(Collectors.toList());
        }

        // Lấy thông tin guard
        Optional<RegisteredPerson> guardOpt = registeredPersonRepository.findById(guardId);
        String guardName = guardOpt.map(RegisteredPerson::getFullName).orElse("Unknown");

        vn.edu.fpt.model.responses.GuardScheduleResponse response = new vn.edu.fpt.model.responses.GuardScheduleResponse();
        response.setGuardId(guardId);
        response.setGuardName(guardName);
        response.setSchedules(schedules);
        response.setFullAccessPermissions(fullAccessPermissions);
        response.setHasAnyAccess(!schedules.isEmpty() || !fullAccessPermissions.isEmpty());

        return response;
    }

    private vn.edu.fpt.model.dtos.GuardFullAccessDTO convertToFullAccessDTO(GuardFullAccess fullAccess) {
        vn.edu.fpt.model.dtos.GuardFullAccessDTO dto = new vn.edu.fpt.model.dtos.GuardFullAccessDTO();
        dto.setGuardId(fullAccess.getGuardId().getId());
        dto.setGuardName(fullAccess.getGuardId().getFullName());
        dto.setCustomerPackageId(fullAccess.getCustomerPackageId());
        dto.setEffectiveFrom(fullAccess.getEffectiveFrom());
        dto.setEffectiveTo(fullAccess.getEffectiveTo());
        dto.setIsActive(fullAccess.getIsActive());
        return dto;
    }

    @Override
    @Transactional
    public void deleteFullAccessByGuardId(Integer guardId) {
        // Validate guard exists
        if (!registeredPersonRepository.existsById(guardId)) {
            throw new RuntimeException("Guard not found with ID: " + guardId);
        }

        // Delete full access permissions for the guard
        guardFullAccessRepository.deleteByGuardId(guardId);
        log.info("Deleted full access permissions for guard with ID: {}", guardId);
    }
}
