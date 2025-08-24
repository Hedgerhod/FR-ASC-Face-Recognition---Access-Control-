package com.fracs.package_service.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.package_service.commons.enums.ErrorCode;
import com.fracs.package_service.commons.enums.SuccessCode;
import com.fracs.package_service.model.requests.PackageCancellationRequestDTO;
import com.fracs.package_service.model.responses.PackageCancellationConfirmResponseDTO;
import com.fracs.package_service.model.responses.PackageCancellationQuoteResponseDTO;
import com.fracs.package_service.services.PackageCancellationService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.LogicalOperator;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/packages/cancellation")
@Slf4j
public class PackageCancellationController {

        @Autowired
        private PackageCancellationService cancellationService;

        /**
         * API 1: Generate cancellation quote and details
         * This API provides detailed information about the cancellation including
         * refund amount
         * and generates a secure token for the confirmation step
         * 
         * @param request Cancellation request details
         * @param userId  User ID from header
         * @return Cancellation quote with refund details and secure token
         */
        @PostMapping("/quote")
        @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
                        "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only authenticated users can request cancellation quotes")
        public BaseResponse getCancellationQuote(
                        @Valid @RequestBody PackageCancellationRequestDTO request,
                        @RequestHeader(name = "X-User-Id", required = false) String userId) {

                log.info("Cancellation quote requested for CustomerPackage ID: {} by user: {}",
                                request.getCustomerPackageId(), userId);

                try {
                        PackageCancellationQuoteResponseDTO quote = cancellationService
                                        .generateCancellationQuote(request, userId);

                        return new SuccessResponse(
                                        SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                                        "Cancellation quote generated successfully",
                                        quote);

                } catch (IllegalArgumentException e) {
                        log.warn("Invalid cancellation quote request: {}", e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus().value(),
                                        "Cancellation quote request failed",
                                        e.getMessage());
                } catch (Exception e) {
                        log.error("Error generating cancellation quote: {}", e.getMessage(), e);
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "Failed to generate cancellation quote",
                                        "An error occurred while processing your cancellation request: "
                                                        + e.getMessage());
                }
        }

        /**
         * API 2: Confirm package cancellation - Ultra-fast processing using cached
         * results
         */
        @PostMapping("/confirm/{cancellationToken}")
        @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
                        "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only authenticated users can confirm cancellations")
        public BaseResponse confirmCancellation(
                        @PathVariable String cancellationToken,
                        @RequestHeader(name = "X-User-Id", required = false) String userId) {

                log.info("Cancellation confirmation requested for token: {} by user: {}", cancellationToken, userId);

                try {
                        PackageCancellationConfirmResponseDTO confirmation = cancellationService
                                        .confirmCancellationFast(cancellationToken, userId);

                        return new SuccessResponse(
                                        SuccessCode.PACKAGE_UPDATED.getHttpStatus().value(),
                                        "Package cancellation confirmed successfully",
                                        confirmation);

                } catch (IllegalArgumentException e) {
                        log.warn("Invalid cancellation confirmation request: {}", e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "Cancellation confirmation failed",
                                        e.getMessage());
                } catch (Exception e) {
                        log.error("Error confirming package cancellation: {}", e.getMessage(), e);
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "Failed to confirm package cancellation",
                                        "An error occurred while processing your cancellation confirmation: "
                                                        + e.getMessage());
                }
        }

        /**
         * API 3: Cancel/abort package cancellation - Remove token from cache
         */
        @PostMapping("/cancel/{cancellationToken}")
        @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
                        "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only authenticated users can cancel cancellations")
        public BaseResponse cancelCancellation(
                        @PathVariable String cancellationToken,
                        @RequestHeader(name = "X-User-Id", required = false) String userId) {

                log.info("Cancellation abort requested for token: {} by user: {}", cancellationToken, userId);

                try {
                        PackageCancellationConfirmResponseDTO confirmation = cancellationService
                                        .cancelCancellation(cancellationToken, userId);

                        return new SuccessResponse(
                                        SuccessCode.PACKAGE_UPDATED.getHttpStatus().value(),
                                        "Package cancellation aborted successfully",
                                        confirmation);

                } catch (IllegalArgumentException e) {
                        log.warn("Invalid cancellation abort request: {}", e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "Cancellation abort failed",
                                        e.getMessage());
                } catch (Exception e) {
                        log.error("Error aborting package cancellation: {}", e.getMessage(), e);
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "Failed to abort package cancellation",
                                        "An error occurred while processing your cancellation abort: "
                                                        + e.getMessage());
                }
        }
}
