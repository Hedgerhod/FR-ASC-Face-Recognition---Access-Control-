package com.fracs.payment_service.commons.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    // Custom business errors
    USER_ID_REQUIRED(400, "User ID is required"),
    INVALID_USER_ID_FORMAT(400, "Invalid user ID format"),
    CUSTOMER_NOT_FOUND(404, "Customer not found"),
    TRANSACTION_NOT_FOUND(404, "Transaction not found"),
    PAYMENT_FAILED(422, "Payment processing failed"),
    PAYMENT_VALIDATION_FAILED(400, "Payment validation failed"),
    PAYMENT_CREATION_FAILED(400, "Payment creation failed"),
    PAYMENT_NOT_FOUND(404, "Payment not found"),
    PAYMENT_EXECUTION_FAILED(400, "Payment execution failed"),
    PAYMENT_CANCEL_FAILED(400, "Failed to cancel payment"),
    WEBHOOK_SIGNATURE_INVALID(401, "Webhook signature verification failed"),
    WEBHOOK_PROCESSING_ERROR(500, "Error processing webhook"),
    INVALID_INTERNAL_TOKEN(401, "Invalid internal token"),
    WEBHOOK_URL_REQUIRED(400, "Webhook URL is required"),
    INSUFFICIENT_FUNDS(422, "Insufficient funds"),
    INVALID_PAYMENT_STATUS(422, "Invalid payment status"),
    PAYMENT_EXPIRED(422, "Payment has expired"),
    DUPLICATE_PAYMENT(409, "Duplicate payment request"),

    // External service errors
    USER_SERVICE_ERROR(503, "User service unavailable"),
    PAYPAL_SERVICE_ERROR(503, "PayPal service unavailable"),
    PACKAGE_SERVICE_ERROR(503, "Package service unavailable"),

    // General errors
    INTERNAL_SERVER_ERROR(500, "Internal server error");

    private final int code;
    private final String message;
}
