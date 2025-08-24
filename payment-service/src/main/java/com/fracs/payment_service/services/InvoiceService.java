package com.fracs.payment_service.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.fracs.payment_service.model.InvoiceDetail;
import com.fracs.payment_service.model.PaymentRequest;
import com.fracs.payment_service.model.PaymentResponse;

import vn.edu.fpt.common.audit.AuditLog;
import vn.edu.fpt.model.enums.AuditActionType;

/**
 * Invoice Service - Handles invoice creation and management using paymentId
 * Completely refactored to remove orderId dependencies
 */
@Service
public class InvoiceService {

    // In-memory storage for invoices (should be replaced with database in
    // production)
    private final ConcurrentHashMap<String, InvoiceDetail> invoiceStorage = new ConcurrentHashMap<>();

    /**
     * Create invoice using paymentId as the primary key - Fixed signature
     */
    @AuditLog(action = AuditActionType.INVOICE_GENERATED, description = "Invoice generated for payment", resourceType = "Invoice")
    public InvoiceDetail createInvoice(PaymentRequest paymentRequest, PaymentResponse paymentResponse, String userId) {
        try {
            String invoiceNumber = generateInvoiceNumber();

            InvoiceDetail invoice = new InvoiceDetail();
            invoice.setInvoiceNumber(invoiceNumber);
            invoice.setPaymentId(paymentResponse.getPaymentId());
            invoice.setCreatedAt(LocalDateTime.now());
            invoice.setUpdatedAt(LocalDateTime.now());

            // Customer Information
            InvoiceDetail.CustomerInfo customer = new InvoiceDetail.CustomerInfo();
            customer.setCustomerId(userId);
            customer.setName("Customer " + userId);
            customer.setEmail("customer@example.com");
            invoice.setCustomer(customer);

            // Invoice Items
            List<InvoiceDetail.InvoiceItem> items = new ArrayList<>();
            InvoiceDetail.InvoiceItem item = new InvoiceDetail.InvoiceItem();
            item.setName("Payment Service");
            item.setDescription(
                    paymentRequest.getDescription() != null ? paymentRequest.getDescription() : "Payment transaction");
            item.setQuantity(1);
            item.setUnitPrice(paymentRequest.getAmount());
            item.setTotalPrice(paymentRequest.getAmount());
            item.setSku("PKG-" + paymentRequest.getCustomerPackageId());
            items.add(item);
            invoice.setItems(items);

            // Payment Information
            InvoiceDetail.PaymentInfo paymentInfo = new InvoiceDetail.PaymentInfo();
            paymentInfo.setPaymentId(paymentResponse.getPaymentId());
            paymentInfo.setApprovalUrl(paymentResponse.getApprovalUrl());
            paymentInfo.setStatus(paymentResponse.getStatus());
            paymentInfo.setMethod("PayPal");
            paymentInfo.setExpiresAt(LocalDateTime.now().plusDays(1));
            invoice.setPayment(paymentInfo);

            // Totals
            invoice.setSubtotal(paymentRequest.getAmount());
            invoice.setTax(BigDecimal.ZERO);
            invoice.setShipping(BigDecimal.ZERO);
            invoice.setTotal(paymentRequest.getAmount());
            invoice.setCurrency(paymentRequest.getCurrency());

            // Status
            invoice.setStatus("PENDING");
            invoice.setPaymentMethod("PayPal");

            // Store invoice with paymentId as key
            invoiceStorage.put(paymentResponse.getPaymentId(), invoice);

            return invoice;

        } catch (Exception e) {
            throw new RuntimeException("Failed to create invoice", e);
        }
    }

    /**
     * Generate unique invoice number
     */
    private String generateInvoiceNumber() {
        return "INV-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Send invoice to customer
     */
    @AuditLog(action = AuditActionType.INVOICE_SENT, description = "Invoice sent to customer", resourceType = "Invoice")
    public boolean sendInvoice(String paymentId, String customerEmail) {
        try {
            InvoiceDetail invoice = invoiceStorage.get(paymentId);
            if (invoice == null) {
                return false;
            }

            // Logic to send invoice via email would go here
            // For now, just simulate success
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Mark invoice as paid
     */
    @AuditLog(action = AuditActionType.INVOICE_PAID, description = "Invoice marked as paid", resourceType = "Invoice")
    public boolean markInvoiceAsPaid(String paymentId) {
        try {
            InvoiceDetail invoice = invoiceStorage.get(paymentId);
            if (invoice == null) {
                return false;
            }

            invoice.setUpdatedAt(LocalDateTime.now());
            invoiceStorage.put(paymentId, invoice);
            return true;

        } catch (Exception e) {
            return false;
        }
    }
}
