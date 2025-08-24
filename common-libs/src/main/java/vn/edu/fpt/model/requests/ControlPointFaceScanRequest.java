package vn.edu.fpt.model.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.fpt.model.enums.AccessDirection;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ControlPointFaceScanRequest {

    @NotNull(message = "Face image file is required")
    private MultipartFile faceImageFile;

    @NotNull(message = "Control Point ID is required")
    @Min(value = 1, message = "Control Point ID must be greater than 0")
    private Integer controlPointId;

    @NotNull(message = "Access Direction is required")
    private AccessDirection accessDirection;

}
