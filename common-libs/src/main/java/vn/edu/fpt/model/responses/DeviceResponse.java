package vn.edu.fpt.model.responses;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceResponse {
    private Long id;
    private String deviceName;
    private String browserInfo;
    private String os;
    private String ipAddress;
    private Instant lastUsedAt;
    private boolean isCurrentDevice;
}
