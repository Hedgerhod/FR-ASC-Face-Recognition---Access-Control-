package com.fracs.payment_service.model;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payment Request Model
 * Represents a payment request without order dependencies
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;

    @Size(max = 3, message = "Currency code must be valid")
    @Builder.Default
    private String currency = "USD";

    @Size(max = 255, message = "Description too long")
    private String description;

    @NotNull(message = "Customer package ID is required")
    @Size(min = 1, max = 255, message = "Customer package ID must be valid")
    private String customerPackageId;

    @Size(max = 255, message = "Return URL too long")
    private String returnUrl;

    @Size(max = 255, message = "Cancel URL too long")
    private String cancelUrl;

    @Size(max = 50, message = "Payment method too long")
    @Builder.Default
    private String method = "paypal";

    @Size(max = 50, message = "Payment intent too long")
    @Builder.Default
    private String intent = "sale";
}
