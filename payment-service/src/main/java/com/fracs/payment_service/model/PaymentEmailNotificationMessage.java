package com.fracs.payment_service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentEmailNotificationMessage {
    @Builder.Default
    private String notificationType = "EMAIL";
    private String recipientEmail;
    private String subject;
    private String htmlContent;
    private String paymentId;
    private String transactionId;
    private String customerName;
}
