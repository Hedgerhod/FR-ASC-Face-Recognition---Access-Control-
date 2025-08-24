package vn.edu.fpt.model.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FaceScanRequest {

    @NotNull(message = "Face image data is required")
    @Size(min = 100, message = "Face image data must be at least 100 characters")
    private String faceImageData;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;

    @Size(max = 100, message = "Serial number must not exceed 100 characters")
    private String serialNumber;
}
