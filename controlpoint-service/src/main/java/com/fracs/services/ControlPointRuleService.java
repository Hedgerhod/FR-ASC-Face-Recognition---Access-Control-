package com.fracs.services;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.ArrayList;

import com.fracs.repositories.IControlPointRuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.fracs.clients.AccessManagementClient;
import com.fracs.repositories.IControlPointRepository;

import vn.edu.fpt.model.dtos.ControlPointRuleDTO;
import vn.edu.fpt.model.dtos.GroupedControlPointRulesDTO;
import vn.edu.fpt.model.entities.ControlPoint;
import vn.edu.fpt.model.entities.ControlPointRule;
import com.fracs.services.impl.ICustomerPackageService;
import vn.edu.fpt.model.responses.ApiResponse;

@Service
public class ControlPointRuleService {
    @Autowired
    private IControlPointRuleRepository controlPointRuleRepository;
    @Autowired
    private IControlPointRepository controlPointRepository;
    @Autowired
    private AccessManagementClient accessManagementClient;
    @Autowired
    private ICustomerPackageService customerPackageService;

    private static final java.util.Set<String> VALID_DAYS = java.util.Set.of("MON", "TUE", "WED", "THU", "FRI", "SAT",
            "SUN");

    public ControlPointRuleDTO getFirstRuleByControlPointId(Integer controlPointId) {
        return controlPointRuleRepository.findFirstByControlPointID_IdOrderByIdAsc(controlPointId)
                .map(this::convertToRuleDTO)
                .orElse(null);
    }

    public ControlPointRuleDTO createDefault24x7Rule(Integer controlPointId) {
        ControlPoint controlPoint = controlPointRepository.findById(controlPointId)
                .orElseThrow(() -> new RuntimeException("ControlPoint not found with id: " + controlPointId));
        // Validate package before creating default rule
        validateCustomerPackageOrThrow(controlPoint);
        ControlPointRule rule = createDefault24x7RuleEntity(controlPoint);
        return convertToRuleDTO(rule);
    }

    public ControlPointRuleDTO getRuleById(Integer ruleId) {
        return controlPointRuleRepository.findById(ruleId)
                .map(this::convertToRuleDTO)
                .orElseThrow(() -> new RuntimeException("ControlPointRule not found with id: " + ruleId));
    }

    public List<ControlPointRuleDTO> getRulesByControlPointId(Integer controlPointId) {
        List<ControlPointRule> rules = controlPointRuleRepository.findByControlPointID_Id(controlPointId);
        return rules.stream().map(this::convertToRuleDTO).collect(Collectors.toList());
    }

    public List<ControlPointRuleDTO> getRulesByRegisterPersonAndControlPoint(Integer registerPersonId, Integer controlPointId) {
        List<Integer> controlPointIds = List.of(controlPointId);
        List<GroupedControlPointRulesDTO> groupedRules = getRulesByRegisterPersonAndControlPoints(registerPersonId, controlPointIds);
        
        // Find rules for the specific control point
        return groupedRules.stream()
                .filter(group -> group.getControlPointId().equals(controlPointId))
                .findFirst()
                .map(GroupedControlPointRulesDTO::getRules)
                .orElse(new ArrayList<>());
    }

    public List<GroupedControlPointRulesDTO> getRulesByRegisterPersonAndControlPoints(Integer registerPersonId,
            List<Integer> controlPointIds) {
        // Step 1: Fetch rule IDs from AccessManagementClient
        List<Integer> ruleIds = accessManagementClient
                .getRuleIdsByRegisterPersonAndControlPoints(registerPersonId, controlPointIds).getData();

        // Step 2: Fetch ControlPointRules using the rule IDs
        List<ControlPointRule> rules = controlPointRuleRepository.findAllByRuleIds(ruleIds);

        // Group rules by control point ID
        Map<Integer, List<ControlPointRuleDTO>> groupedRules = rules.stream()
                .collect(Collectors.groupingBy(
                        rule -> rule.getControlPointID().getId(),
                        Collectors.mapping(this::convertToRuleDTO, Collectors.toList())));

        // Return grouped rules as a list of GroupedControlPointRulesDTO
        return groupedRules.entrySet().stream()
                .map(entry -> new GroupedControlPointRulesDTO(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    public List<ControlPointRuleDTO> getRulesByIds(List<Integer> ruleIds) {
        List<vn.edu.fpt.model.entities.ControlPointRule> rules = controlPointRuleRepository.findAllById(ruleIds);
        return rules.stream().map(this::convertToRuleDTO).collect(java.util.stream.Collectors.toList());
    }

    public Page<ControlPointRuleDTO> getRulesByControlPointIdPaged(Integer controlPointId, int page, int size) {
        Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);
        Page<ControlPointRule> rulesPage = controlPointRuleRepository
                .findAllByControlPointID_Id(controlPointId, pageable);
        return rulesPage.map(this::convertToRuleDTO);
    }

    public Page<ControlPointRuleDTO> searchRules(Integer controlPointId, String keyword, int page, int size,
            LocalDate startDate, LocalDate endDate) {
        Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);
        Page<ControlPointRule> rulesPage = controlPointRuleRepository.searchByControlPointIdAndKeyword(controlPointId,
                keyword, startDate, endDate, pageable);
        return rulesPage.map(this::convertToRuleDTO);
    }

    private ControlPointRule createDefault24x7RuleEntity(ControlPoint controlPoint) {
        ControlPointRule defaultRule = new ControlPointRule();
        defaultRule.setControlPointID(controlPoint);
        defaultRule.setRuleType("24/7_ACCESS");
        defaultRule.setRuleDetails("Default 24/7 access rule for " + controlPoint.getName());
        defaultRule.setStartDate(null);
        defaultRule.setEndDate(null);
        defaultRule.setStartTime(null);
        defaultRule.setEndTime(null);
        defaultRule.setDaysOfWeek(null);
        defaultRule.setIsActive(true);
        defaultRule.setCreatedAt(Instant.now());
        defaultRule.setUpdatedAt(Instant.now());
        return controlPointRuleRepository.save(defaultRule);
    }

    private ControlPointRuleDTO convertToRuleDTO(ControlPointRule rule) {
        if (rule == null)
            return null;
        return new ControlPointRuleDTO(
                rule.getId(),
                rule.getControlPointID() != null ? rule.getControlPointID().getId().longValue() : null,
                rule.getRuleType(),
                rule.getRuleDetails(),
                rule.getStartDate(),
                rule.getEndDate(),
                rule.getStartTime(),
                rule.getEndTime(),
                rule.getDaysOfWeek(),
                rule.getIsActive(),
                rule.getCreatedAt(),
                rule.getUpdatedAt());
    }

    public List<ControlPointRuleDTO> getRulesByCustomerPackageId(Long customerPackageId) {
        return controlPointRuleRepository.findAllByCustomerPackageId(customerPackageId)
                .stream()
                .map(this::convertToRuleDTO)
                .collect(Collectors.toList());
    }

    private String normalizeDaysOfWeek(String daysOfWeek) {
        if (daysOfWeek == null || daysOfWeek.trim().isEmpty())
            return null;
        String normalized = daysOfWeek.replaceAll("\\s+", "").replaceAll(",+", ",").replaceAll("^,+|,+$", "");
        return normalized.isEmpty() ? null : normalized;
    }

    /**
     * Validate logic cho rule input.
     * 
     * @param dto      Dữ liệu rule cần kiểm tra
     * @param isUpdate true nếu là update (chỉ validate trường được truyền lên),
     *                 false nếu là create (validate nghiêm ngặt tất cả trường)
     */
    private void validateRuleInput(ControlPointRuleDTO dto, boolean isUpdate) {
        // Normalize daysOfWeek before validate
        if (dto.getDaysOfWeek() != null) {
            String normalized = normalizeDaysOfWeek(dto.getDaysOfWeek());
            dto.setDaysOfWeek(normalized);
        }

        boolean hasStartDate = dto.getStartDate() != null;
        boolean hasEndDate = dto.getEndDate() != null;
        if (hasStartDate ^ hasEndDate) {
            throw new IllegalArgumentException(
                    "Both startDate and endDate must be provided together, or both left empty");
        }

        boolean hasStartTime = dto.getStartTime() != null;
        boolean hasEndTime = dto.getEndTime() != null;
        if (hasStartTime ^ hasEndTime) {
            throw new IllegalArgumentException(
                    "Both startTime and endTime must be provided together, or both left empty");
        }

        // Validate daysOfWeek: use Set for O(1) lookup, auto-normalize
        if (dto.getDaysOfWeek() != null) {
            String[] inputDays = dto.getDaysOfWeek().replaceAll("\\s+", "").toUpperCase().split(",");
            StringBuilder normalized = new StringBuilder();
            for (int i = 0; i < inputDays.length; i++) {
                String day = inputDays[i];
                if (!VALID_DAYS.contains(day)) {
                    throw new IllegalArgumentException("daysOfWeek only values allowed: MON,TUE,WED,THU,FRI,SAT,SUN");
                }
                normalized.append(day);
                if (i < inputDays.length - 1)
                    normalized.append(",");
            }
            dto.setDaysOfWeek(normalized.toString());
        }

        if (hasStartDate && hasEndDate && dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new IllegalArgumentException("endDate must be after or equal to startDate");
        }
        if (hasStartTime && hasEndTime
                && (dto.getEndTime().equals(dto.getStartTime()) || dto.getEndTime().isBefore(dto.getStartTime()))) {
            throw new IllegalArgumentException("endTime must be after startTime");
        }
    }

    public ControlPointRuleDTO createRule(ControlPointRuleDTO dto) {
        validateRuleInput(dto, false);
        // Validate logic
        ControlPoint controlPoint = controlPointRepository.findById(dto.getControlPointId().intValue())
                .orElseThrow(() -> new RuntimeException("ControlPoint not found with id: " + dto.getControlPointId()));
        // Validate package before creating rule
        validateCustomerPackageOrThrow(controlPoint);
        ControlPointRule rule = new ControlPointRule();
        rule.setControlPointID(controlPoint);
        rule.setRuleType(dto.getRuleType());
        rule.setRuleDetails(dto.getRuleDetails());
        rule.setStartDate(dto.getStartDate());
        rule.setEndDate(dto.getEndDate());
        rule.setStartTime(dto.getStartTime());
        rule.setEndTime(dto.getEndTime());
        rule.setDaysOfWeek(dto.getDaysOfWeek());
        rule.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        rule.setCreatedAt(Instant.now());
        rule.setUpdatedAt(Instant.now());
        return convertToRuleDTO(controlPointRuleRepository.save(rule));
    }

    public ControlPointRuleDTO updateRule(Integer id, ControlPointRuleDTO dto) {
        validateRuleInput(dto, true);
        ControlPointRule rule = controlPointRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ControlPointRule not found with id: " + id));
        // If target control point changes, validate new package; otherwise validate current
        if (dto.getControlPointId() != null) {
            ControlPoint controlPoint = controlPointRepository.findById(dto.getControlPointId().intValue())
                    .orElseThrow(
                            () -> new RuntimeException("ControlPoint not found with id: " + dto.getControlPointId()));
            validateCustomerPackageOrThrow(controlPoint);
            rule.setControlPointID(controlPoint);
        } else {
            validateCustomerPackageOrThrow(rule.getControlPointID());
        }
        if (dto.getRuleType() != null && !dto.getRuleType().trim().isEmpty())
            rule.setRuleType(dto.getRuleType());
        else
            throw new IllegalArgumentException("RuleType cannot be null or empty.");

        if (dto.getRuleDetails() != null && !dto.getRuleDetails().trim().isEmpty())
            rule.setRuleDetails(dto.getRuleDetails());
        else
            throw new IllegalArgumentException("RuleDetails cannot be null or empty.");

        if (dto.getIsActive() != null)
            rule.setIsActive(dto.getIsActive());

        rule.setStartDate(dto.getStartDate());
        rule.setEndDate(dto.getEndDate());
        rule.setStartTime(dto.getStartTime());
        rule.setEndTime(dto.getEndTime());
        rule.setDaysOfWeek(dto.getDaysOfWeek());
        rule.setUpdatedAt(Instant.now());
        return convertToRuleDTO(controlPointRuleRepository.save(rule));
    }

    public ControlPointRuleDTO setActiveStatus(Integer id, Boolean isActive) {
        ControlPointRule rule = controlPointRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ControlPointRule not found with id: " + id));
        // Validate package before toggling status
        validateCustomerPackageOrThrow(rule.getControlPointID());
        rule.setIsActive(isActive);
        rule.setUpdatedAt(Instant.now());
        return convertToRuleDTO(controlPointRuleRepository.save(rule));
    }

    /**
     * Tìm rule theo control point và time schedule, nếu không có thì tạo mới
     */
    public Integer findOrCreateRuleBySchedule(Integer controlPointId,
            LocalDate startDate,
            LocalDate endDate,
            LocalTime startTime,
            LocalTime endTime,
            String daysOfWeek) {

        // Validate basic parameters
        if (controlPointId == null) {
            throw new IllegalArgumentException("controlPointId cannot be null");
        }

        // Validate customer package for the control point
        ControlPoint controlPoint = controlPointRepository.findById(controlPointId)
                .orElseThrow(() -> new RuntimeException("ControlPoint not found with id: " + controlPointId));
        validateCustomerPackageOrThrow(controlPoint);

        // Normalize and validate daysOfWeek
        final String normalizedDaysOfWeek;
        if (daysOfWeek != null && !daysOfWeek.trim().isEmpty()) {
            String temp = normalizeDaysOfWeek(daysOfWeek);
            // Check if normalized result is empty after cleaning
            if (temp == null || temp.trim().isEmpty()) {
                normalizedDaysOfWeek = null;
            } else {
                String[] inputDays = temp.replaceAll("\\s+", "").toUpperCase().split(",");
                for (String day : inputDays) {
                    if (!VALID_DAYS.contains(day)) {
                        throw new IllegalArgumentException(
                                "daysOfWeek only values allowed: MON,TUE,WED,THU,FRI,SAT,SUN. Invalid day: " + day);
                    }
                }
                normalizedDaysOfWeek = temp;
            }
        } else {
            normalizedDaysOfWeek = null;
        }

        // Tìm rule đã tồn tại với các tiêu chí giống hệt
        // Lấy tất cả rules của control point rồi filter trong Java để tránh SQL
        // complexity
        List<ControlPointRule> allRules = controlPointRuleRepository.findByControlPointIdAndActive(controlPointId);

        Optional<ControlPointRule> existingRule = allRules.stream()
                .filter(rule -> {
                    // So sánh với null handling
                    return Objects.equals(startDate, rule.getStartDate()) &&
                            Objects.equals(endDate, rule.getEndDate()) &&
                            Objects.equals(startTime, rule.getStartTime()) &&
                            Objects.equals(endTime, rule.getEndTime()) &&
                            Objects.equals(normalizedDaysOfWeek, rule.getDaysOfWeek());
                })
                .findFirst();

        if (existingRule.isPresent()) {
            return existingRule.get().getId();
        }

        // Nếu không tìm thấy, tạo rule mới
        // Reuse loaded controlPoint
        ControlPointRule newRule = new ControlPointRule();
        newRule.setControlPointID(controlPoint);
        newRule.setRuleType("CUSTOM_SCHEDULE");

        // Build rule details description with null handling
        StringBuilder ruleDetails = new StringBuilder("Custom schedule rule for " + controlPoint.getName());
        if (startDate != null || endDate != null) {
            ruleDetails.append(" from ").append(startDate).append(" to ").append(endDate);
        }
        if (startTime != null || endTime != null) {
            ruleDetails.append(" time ").append(startTime).append("-").append(endTime);
        }
        if (normalizedDaysOfWeek != null) {
            ruleDetails.append(" days ").append(normalizedDaysOfWeek);
        }

        newRule.setRuleDetails(ruleDetails.toString());

        // Set values directly - now allowing nulls
        newRule.setStartDate(startDate);
        newRule.setEndDate(endDate);
        newRule.setStartTime(startTime);
        newRule.setEndTime(endTime);
        newRule.setDaysOfWeek(normalizedDaysOfWeek);
        newRule.setIsActive(true);
        newRule.setCreatedAt(Instant.now());
        newRule.setUpdatedAt(Instant.now());

        ControlPointRule savedRule = controlPointRuleRepository.save(newRule);
        return savedRule.getId();
    }

    public void deleteRule(Integer id) {
        Optional<ControlPointRule> rule = controlPointRuleRepository.findById(id);
        if (rule.isEmpty()) {
            throw new IllegalArgumentException("Rule not found with id: " + id);
        }

        // Check if the rule is referenced in RegisteredPersonAccess
        boolean isReferenced = accessManagementClient.existsByRuleId(id).getData();
        if (isReferenced) {
            try {
                // Delete all RegisteredPersonAccess linked to this rule
                accessManagementClient.deleteRegisteredPersonAccessByRuleId(id);
            } catch (Exception e) {
                throw new RuntimeException("Failed to delete RegisteredPersonAccess for rule id: " + id, e);
            }
        }

        // Validate package before deletion
        validateCustomerPackageOrThrow(rule.get().getControlPointID());
        controlPointRuleRepository.deleteById(id);
    }

    public List<ControlPointRuleDTO> getActiveRulesByControlPointId(Integer controlPointId) {
        List<ControlPointRule> activeRules = controlPointRuleRepository.findAllByControlPointID_IdAndIsActive(controlPointId, true);
        return activeRules.stream().map(this::convertToRuleDTO).collect(Collectors.toList());
    }

    private void validateCustomerPackageOrThrow(ControlPoint controlPoint) {
        if (controlPoint == null || controlPoint.getCustomerPackageID() == null
                || controlPoint.getCustomerPackageID().getId() == null) {
            throw new RuntimeException("ControlPoint missing customer package. Cannot proceed.");
        }
        Long customerPackageId = controlPoint.getCustomerPackageID().getId().longValue();
        boolean isValid = customerPackageService.validateCustomerPackage(customerPackageId);
        if (!isValid) {
            throw new RuntimeException("Your service has expired. Please renew to continue.");
        }
    }
}
