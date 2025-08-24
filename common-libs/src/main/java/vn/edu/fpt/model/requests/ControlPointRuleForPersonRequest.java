package vn.edu.fpt.model.requests;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ControlPointRuleForPersonRequest {

    @NotNull(message = "registerPersonId is required")
    private Integer registerPersonId;

    @NotNull(message = "controlPointIds is required")
    private List<Integer> controlPointIds;
}
