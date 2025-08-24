package com.fracs.payment_service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentResponse {
    private String paymentId;
    private String status;
    private String approvalUrl;
    private String payerId;
    private String paymentMethod;
    private String intent;
    private String state;
    private Double amount;
    private String currency;
    private String description;
    private String createTime;
    private String updateTime;
    private String errorMessage;
    private boolean success;

    // For successful payments
    private String transactionId;
    private String receiptId;
    private String totalAmount;
    private String feeAmount;

    // Static factory methods for convenience
    public static PaymentResponse success(String paymentId, String approvalUrl) {
        return PaymentResponse.builder()
                .paymentId(paymentId)
                .approvalUrl(approvalUrl)
                .success(true)
                .status("created")
                .build();
    }

    public static PaymentResponse failure(String errorMessage) {
        return PaymentResponse.builder()
                .success(false)
                .errorMessage(errorMessage)
                .status("failed")
                .build();
    }

    public static PaymentResponse executed(String paymentId, String transactionId, String status) {
        return PaymentResponse.builder()
                .paymentId(paymentId)
                .transactionId(transactionId)
                .status(status)
                .success("approved".equals(status))
                .build();
    }
}
