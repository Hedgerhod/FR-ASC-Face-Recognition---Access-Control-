package vn.edu.fpt.model.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ControlPointRuleDTO {
    private Integer id;
    @NotNull(message = "controlPointId is required")
    private Long controlPointId;
    @NotBlank(message = "ruleType is required")
    @Size(max = 50, message = "ruleType must be at most 50 characters")
    private String ruleType;
    @NotBlank(message = "ruleDetails is required")
    private String ruleDetails;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String daysOfWeek;
    private Boolean isActive;
    private Instant createdAt;
    private Instant updatedAt;
}
