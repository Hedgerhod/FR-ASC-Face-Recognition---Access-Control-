package vn.edu.fpt.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisteredPersonDTO {
    private Long id;
    private Long customerPackageId;
    private String fullName;
    private String identifierCode;
    private String role;
    private String faceImageUrl;
    private String faceId;
    private byte[] faceImageHash;
    private Instant registerDate;
    private Boolean isActive;
    private Instant createdAt;
    private Instant updatedAt;
    private String phone;
    private Boolean isRegistered;
    private List<ControlPointDTO> controlPoints;
}
