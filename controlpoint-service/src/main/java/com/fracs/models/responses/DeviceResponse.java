package com.fracs.models.responses;

import com.fracs.models.dtos.DeviceDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceResponse {
    private DeviceDTO device;
    private String controlPointName;
    private String integrationName;
}
