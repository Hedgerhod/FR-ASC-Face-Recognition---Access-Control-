package vn.edu.fpt.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class GroupedControlPointRulesDTO {
    private Integer controlPointId;
    private List<ControlPointRuleDTO> rules;
}
