package com.fracs.payment_service.commons.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SuccessCode {
    // Custom business success codes
    TRANSACTIONS_RETRIEVED(200, "Transactions retrieved successfully"),
    PAYMENT_CREATED(200, "Payment created successfully"),
    PAYMENT_EXECUTED(200, "Payment executed successfully"),
    PAYMENT_CANCELLED(200, "Payment cancelled successfully"),
    PAYMENT_STATUS_RETRIEVED(200, "Payment status retrieved successfully"),
    PAYMENT_CONFIRMED(200, "Payment confirmed successfully"),
    WEBHOOK_REGISTERED(200, "Webhook registered successfully"),
    WEBHOOK_PROCESSED(200, "Webhook processed successfully"),
    REFUND_PROCESSED(200, "Refund processed successfully"),
    REFUND_HISTORY_RETRIEVED(200, "Refund history retrieved successfully"),
    HEALTH_CHECK_SUCCESS(200, "Payment service is healthy"),
    CUSTOMER_FOUND(200, "Customer found successfully"),
    APPROVAL_URL_GENERATED(200, "Approval URL generated successfully"),

    // Transaction specific
    TRANSACTION_CONVERTED(200, "Transaction converted successfully"),
    PACKAGE_INFO_RETRIEVED(200, "Package information retrieved successfully"),

    // Service operations
    USER_SERVICE_SUCCESS(200, "User service operation completed"),
    PAYPAL_SERVICE_SUCCESS(200, "PayPal service operation completed"),
    PACKAGE_SERVICE_SUCCESS(200, "Package service operation completed");

    private final int code;
    private final String message;
}
