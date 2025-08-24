package vn.edu.fpt.model.dtos;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GuardFullAccessDTO {
  private Integer guardId;
  private String guardName;
  private Integer customerPackageId;
  private String customerPackageName;
  private LocalDate effectiveFrom;
  private LocalDate effectiveTo;
  private Boolean isActive = true;
}
