package com.fracs.package_service.model.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageCancellationRequestDTO {

    @NotNull(message = "Customer package ID is required")
    private Integer customerPackageId;

    @NotBlank(message = "Cancellation reason is required")
    private String cancellationReason;

    private String additionalNotes;

    // Note: This field is optional for quote API but can be used for direct
    // cancellation requests
    private String confirmation; // Should be "CONFIRM" to proceed with cancellation or "CANCEL" to cancel
                                 // cancellation
}
