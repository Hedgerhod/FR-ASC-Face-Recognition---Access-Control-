package com.fracs.access_control_service.model.cache;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Slim cache payload for ControlPoint to avoid complex entity serialization.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ControlPointCache {
  private Integer id;
  private String name;
  private String description;
  private String location;
  private Integer customerPackageId; // may be null
}
