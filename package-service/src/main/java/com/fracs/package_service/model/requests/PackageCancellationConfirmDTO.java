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
public class PackageCancellationConfirmDTO {

    @NotNull(message = "Customer package ID is required")
    private Integer customerPackageId;

    @NotBlank(message = "Cancellation token is required")
    private String cancellationToken;

    @NotBlank(message = "Confirmation is required")
    private String confirmation; // Should be "CONFIRM" to proceed with cancellation or "CANCEL" to abort
                                 // cancellation
}
