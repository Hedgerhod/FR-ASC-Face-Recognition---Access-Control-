package vn.edu.fpt.model.responses;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.fpt.model.dtos.GuardFullAccessDTO;
import vn.edu.fpt.model.dtos.GuardScheduleDTO;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GuardScheduleResponse {
  private List<GuardScheduleDTO> schedules;
  private List<GuardFullAccessDTO> fullAccessPermissions;
  private Integer guardId;
  private String guardName;
  private Boolean hasAnyAccess;
}
