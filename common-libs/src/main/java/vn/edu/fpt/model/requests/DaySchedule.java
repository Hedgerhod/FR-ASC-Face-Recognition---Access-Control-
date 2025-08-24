package vn.edu.fpt.model.requests;

import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DaySchedule {
    @NotNull(message = "Day of week is required")
    @Pattern(regexp = "^(MON|TUE|WED|THU|FRI|SAT|SUN)$", message = "Day of week must be MON, TUE, WED, THU, FRI, SAT, or SUN")
    private String dayOfWeek;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;
}
