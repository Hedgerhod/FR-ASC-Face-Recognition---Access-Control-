package vn.edu.fpt.model.requests;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.fpt.model.validators.ValidGuardScheduleRequest;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ValidGuardScheduleRequest
public class GuardScheduleRequest {
    @NotNull(message = "Guard ID is required")
    private Integer guardId;

    @NotNull(message = "Control Point ID is required")
    private Integer controlPointId;

    // Option 1: Simple schedule - same time for multiple days
    private List<@Pattern(regexp = "^(MON|TUE|WED|THU|FRI|SAT|SUN)$", message = "Day of week must be MON, TUE, WED, THU, FRI, SAT, or SUN") String> daysOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;

    // Option 2: Detailed schedule - different times for each day
    @Valid
    private List<DaySchedule> daySchedules;

    @NotNull(message = "Effective from date is required")
    private LocalDate effectiveFrom;

    private LocalDate effectiveTo;

    /**
     * Kiểm tra xem request có sử dụng lịch trình chi tiết hay không
     */
    public boolean isDetailedSchedule() {
        return daySchedules != null && !daySchedules.isEmpty();
    }

    /**
     * Kiểm tra xem request có sử dụng lịch trình đơn giản hay không
     */
    public boolean isSimpleSchedule() {
        return daysOfWeek != null && !daysOfWeek.isEmpty() && startTime != null && endTime != null;
    }
}
