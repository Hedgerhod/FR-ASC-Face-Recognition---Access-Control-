package vn.edu.fpt.model.requests;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GuardAccessCheckRequest {
    @NotNull(message = "Guard ID is required")
    private Integer guardId;

    @NotNull(message = "Control Point ID is required")
    private Integer controlPointId;
}
