package com.fracs.package_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.fracs.package_service.model.dtos.ApiResponseDTO;
import com.fracs.package_service.model.requests.PaymentCreateRequestDTO;
import com.fracs.package_service.model.requests.SimpleRefundRequest;

import jakarta.validation.Valid;

@FeignClient(name = "payment-service", contextId = "packagePaymentClient")
public interface PaymentServiceClient {
        /**
         * Create payment via internal API of payment-service
         * 
         * @param paymentRequest Payment creation request
         * @param userId         User ID requesting the payment
         * @param serviceId      Service ID (package-service)
         * @return Payment creation response with approval URL
         */
        @PostMapping("/api/internal/payments/create")
        ResponseEntity<ApiResponseDTO<Object>> createPayment(
                        @Valid @RequestBody PaymentCreateRequestDTO paymentRequest,
                        @RequestHeader(name = "X-User-Id") String userId,
                        @RequestHeader(name = "X-Service-Id") String serviceId);

        /**
         * Simple refund processing using CustomerPackageID
         * Automatically finds the latest completed payment for refund
         */
        @PostMapping("/api/internal/payments/refund")
        ResponseEntity<ApiResponseDTO<Object>> processSimpleRefund(
                        @Valid @RequestBody SimpleRefundRequest refundRequest,
                        @RequestHeader(name = "X-User-Id", required = false) String userId,
                        @RequestHeader(name = "X-Service-Id") String serviceId);
}
