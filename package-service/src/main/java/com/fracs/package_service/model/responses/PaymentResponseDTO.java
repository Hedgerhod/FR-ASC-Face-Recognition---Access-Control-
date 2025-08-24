package com.fracs.package_service.model.responses;

import java.math.BigDecimal;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponseDTO {

    private boolean success;
    private String paymentId;
    private String approvalUrl;
    private String status;
    private String transactionId;
    private BigDecimal amount;
    private String currency;
    private String errorMessage;
    private String method;
    private String intent;
    private Map<String, Object> metadata;
}
