package com.fracs.package_service.model.requests;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCustomerPackageRequestDTO {

  @Size(max = 255, message = "Location name must not exceed 255 characters")
  private String locationName;

  @Size(max = 255, message = "Area must not exceed 255 characters")
  private String area;
}
