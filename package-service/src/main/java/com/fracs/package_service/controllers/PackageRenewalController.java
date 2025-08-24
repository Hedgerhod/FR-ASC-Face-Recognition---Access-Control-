package com.fracs.package_service.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.package_service.model.requests.PackageRenewalRequestDTO;
import com.fracs.package_service.model.responses.PackageRenewalConfirmResponseDTO;
import com.fracs.package_service.model.responses.PackageRenewalQuoteResponseDTO;
import com.fracs.package_service.model.responses.PaymentResponseDTO;
import com.fracs.package_service.services.PackageRenewalService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.LogicalOperator;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/package-renewal")
@Validated
@Slf4j
public class PackageRenewalController {

        @Autowired
        private PackageRenewalService packageRenewalService;

        /**
         * API 1: Get renewal quote - Calculate renewal cost and cache result
         * Optimized for complex calculations with caching for fast confirm
         */
        @PostMapping("/quote")
        @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
                        "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can request renewal quotes")
        public BaseResponse getRenewalQuote(
                        @Valid @RequestBody PackageRenewalRequestDTO request) {

                log.info("Received renewal quote request for customer package ID: {}", request.getCustomerPackageId());

                try {
                        PackageRenewalQuoteResponseDTO response = packageRenewalService.getRenewalQuote(request);

                        log.info("Renewal quote generated successfully. Customer package ID: {}, Token: {}, Final amount: {}",
                                        request.getCustomerPackageId(), response.getRenewalToken(),
                                        response.getFinalAmount());

                        return new SuccessResponse(
                                        HttpStatus.OK.value(),
                                        "Package renewal quote generated successfully",
                                        response);

                } catch (RuntimeException e) {
                        log.error("Business logic error in renewal quote: {}", e.getMessage());
                        return new ErrorResponse(
                                        HttpStatus.BAD_REQUEST.value(),
                                        "Package renewal quote failed",
                                        e.getMessage());

                } catch (Exception e) {
                        log.error("Unexpected error in renewal quote", e);
                        return new ErrorResponse(
                                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                        "Package renewal quote failed",
                                        "An unexpected error occurred while generating renewal quote: "
                                                        + e.getMessage());
                }
        }

        /**
         * API 3: Cancel renewal - Remove token from cache
         */
        @PostMapping("/cancel/{renewalToken}")
        @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
                        "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can cancel renewals")
        public BaseResponse cancelRenewal(
                        @PathVariable String renewalToken,
                        @RequestHeader(name = "X-User-Id", required = false) String userId) {

                log.info("Received renewal cancellation request for token: {}", renewalToken);

                try {
                        PackageRenewalConfirmResponseDTO response = packageRenewalService
                                        .cancelRenewal(renewalToken, userId);

                        log.info("Renewal cancelled successfully. Customer package ID: {}",
                                        response.getCustomerPackageId());

                        return new SuccessResponse(
                                        HttpStatus.OK.value(),
                                        "Package renewal cancelled successfully",
                                        response);

                } catch (RuntimeException e) {
                        log.error("Business logic error in renewal cancellation: {}", e.getMessage());

                        return new ErrorResponse(
                                        HttpStatus.BAD_REQUEST.value(),
                                        "Package renewal cancellation failed",
                                        e.getMessage());

                } catch (Exception e) {
                        log.error("Unexpected error in renewal cancellation", e);

                        return new ErrorResponse(
                                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                        "Package renewal cancellation failed",
                                        "An unexpected error occurred during cancellation processing");
                }
        }

        /**
         * API 4: Create payment for package renewal using renewal token
         * This API creates a payment for the renewal quote that was previously
         * generated
         */
        @PostMapping("/payment/{renewalToken}")
        @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
                        "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can create renewal payments")
        public BaseResponse createPaymentFromRenewalToken(
                        @PathVariable String renewalToken,
                        @RequestHeader(name = "X-User-Id", required = false) String userId) {

                log.info("Payment creation requested for renewal token: {} by user: {}", renewalToken, userId);

                try {
                        // Create payment for the renewal
                        PaymentResponseDTO paymentResponse = packageRenewalService
                                        .createPaymentFromRenewalToken(renewalToken, userId);

                        if (paymentResponse != null && paymentResponse.isSuccess()) {
                                log.info("Payment created successfully for renewal token: {} with payment ID: {}",
                                                renewalToken, paymentResponse.getPaymentId());

                                return new SuccessResponse(
                                                HttpStatus.OK.value(),
                                                "Payment created successfully for package renewal",
                                                paymentResponse);
                        } else {
                                String errorMsg = paymentResponse != null ? paymentResponse.getErrorMessage()
                                                : "Unknown error occurred";
                                log.error("Payment creation failed for renewal token: {} - Error: {}",
                                                renewalToken, errorMsg);

                                return new ErrorResponse(
                                                HttpStatus.BAD_REQUEST.value(),
                                                "Payment creation failed",
                                                errorMsg);
                        }

                } catch (RuntimeException e) {
                        log.error("Business logic error in renewal payment creation: {}", e.getMessage());

                        return new ErrorResponse(
                                        HttpStatus.BAD_REQUEST.value(),
                                        "Payment creation failed",
                                        e.getMessage());

                } catch (Exception e) {
                        log.error("Unexpected error in renewal payment creation", e);

                        return new ErrorResponse(
                                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                        "Payment creation failed",
                                        "An unexpected error occurred while creating payment for renewal: "
                                                        + e.getMessage());
                }
        }
}
