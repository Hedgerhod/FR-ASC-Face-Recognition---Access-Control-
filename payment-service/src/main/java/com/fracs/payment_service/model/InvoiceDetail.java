package com.fracs.payment_service.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceDetail {
    private String invoiceNumber;
    private String paymentId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Customer Information
    private CustomerInfo customer;

    // Invoice Items
    private List<InvoiceItem> items;

    // Payment Information
    private PaymentInfo payment;

    // Totals
    private BigDecimal subtotal;
    private BigDecimal tax;
    private BigDecimal shipping;
    private BigDecimal total;
    private String currency;

    // Status
    private String status; // PENDING, PAID, CANCELLED, FAILED
    private String paymentMethod;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerInfo {
        private String name;
        private String email;
        private String phone;
        private String address;
        private String customerId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InvoiceItem {
        private String name;
        private String description;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
        private String sku;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentInfo {
        private String paymentId;
        private String approvalUrl;
        private String status;
        private String method;
        private LocalDateTime expiresAt;
        private String redirectUrl;
    }
}
