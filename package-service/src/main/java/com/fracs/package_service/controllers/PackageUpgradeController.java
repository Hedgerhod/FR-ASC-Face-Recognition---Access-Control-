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
import com.fracs.package_service.model.requests.PackageUpgradeRequestDTO;
import com.fracs.package_service.model.responses.PackageUpgradeCancelResponseDTO;
import com.fracs.package_service.model.responses.PackageUpgradeQuoteResponseDTO;
import com.fracs.package_service.services.IPackageUpgradeService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.LogicalOperator;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/packages/upgrade")
@Slf4j
public class PackageUpgradeController {

        @Autowired
        private IPackageUpgradeService packageUpgradeService;

        /**
         * Get package upgrade quote with pricing information
         * This API allows customers to see upgrade costs and remaining value
         * calculation
         * before confirming the upgrade
         * 
         * @param requestDTO Package upgrade request details
         * @param userId     User ID from header
         * @return Upgrade quote with detailed pricing breakdown
         */
        @PostMapping("/quote")
        @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
                        "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can request upgrade quotes")
        public BaseResponse getUpgradeQuote(
                        @Valid @RequestBody PackageUpgradeRequestDTO requestDTO,
                        @RequestHeader(name = "X-User-Id", required = false) String userId) {

                log.info("Package upgrade quote requested for CustomerPackage ID: {} to Package ID: {} by user: {}",
                                requestDTO.getCustomerPackageId(), requestDTO.getNewPackageId(), userId);

                try {
                        // Validate userId
                        if (userId == null || userId.trim().isEmpty()) {
                                return new ErrorResponse(
                                                ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                                "Authentication required",
                                                "User ID is required for package upgrade quote");
                        }

                        // Get upgrade quote
                        PackageUpgradeQuoteResponseDTO quote = packageUpgradeService.getUpgradeQuote(requestDTO,
                                        userId);

                        return new SuccessResponse(
                                        SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                                        "Package upgrade quote generated successfully",
                                        quote);

                } catch (IllegalArgumentException e) {
                        log.warn("Invalid upgrade quote request: {}", e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "Package upgrade quote failed",
                                        e.getMessage());
                } catch (Exception e) {
                        log.error("Error generating package upgrade quote: {}", e.getMessage(), e);
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "Package upgrade quote failed",
                                        "An error occurred while generating upgrade quote: " + e.getMessage());
                }
        }

        /**
         * Cancel package upgrade
         * This API allows customers to cancel an upgrade quote that they have received
         * 
         * @param upgradeToken Upgrade token from quote to cancel
         * @param userId       User ID from header
         * @return Cancellation confirmation
         */
        @PostMapping("/cancel/{upgradeToken}")
        @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
                        "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can cancel upgrades")
        public BaseResponse cancelUpgrade(
                        @PathVariable String upgradeToken,
                        @RequestHeader(name = "X-User-Id", required = false) String userId) {

                log.info("Package upgrade cancellation requested for token: {} by user: {}", upgradeToken, userId);

                try {
                        // Validate userId
                        if (userId == null || userId.trim().isEmpty()) {
                                return new ErrorResponse(
                                                ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                                "Authentication required",
                                                "User ID is required for package upgrade cancellation");
                        }

                        // Process upgrade cancellation
                        PackageUpgradeCancelResponseDTO cancellation = packageUpgradeService.cancelUpgrade(upgradeToken,
                                        userId);

                        return new SuccessResponse(
                                        SuccessCode.PACKAGE_UPDATED.getHttpStatus().value(),
                                        "Package upgrade cancelled successfully",
                                        cancellation);

                } catch (IllegalArgumentException e) {
                        log.warn("Invalid upgrade cancellation request: {}", e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "Package upgrade cancellation failed",
                                        e.getMessage());
                } catch (Exception e) {
                        log.error("Error cancelling package upgrade: {}", e.getMessage(), e);
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "Package upgrade cancellation failed",
                                        "An error occurred while cancelling your upgrade: " + e.getMessage());
                }
        }

        /**
         * Create payment for package upgrade using upgrade token
         * This API creates a payment for the upgrade quote that was previously
         * generated
         * 
         * @param upgradeToken Upgrade token from quote
         * @param userId       User ID from header
         * @return Payment details for the upgrade
         */
        @PostMapping("/payment/{upgradeToken}")
        @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
                        "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can create upgrade payments")
        public BaseResponse createPaymentFromUpgradeToken(
                        @PathVariable String upgradeToken,
                        @RequestHeader(name = "X-User-Id", required = false) String userId) {

                log.info("Payment creation requested for upgrade token: {} by user: {}", upgradeToken, userId);

                try {
                        // Validate userId
                        if (userId == null || userId.trim().isEmpty()) {
                                return new ErrorResponse(
                                                ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                                "Authentication required",
                                                "User ID is required for payment creation");
                        }

                        // Create payment for the upgrade
                        var payment = packageUpgradeService.createPaymentFromUpgradeToken(
                                        upgradeToken, userId);

                        if (payment != null && payment.isSuccess()) {
                                return new SuccessResponse(
                                                SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                                                "Payment created successfully for package upgrade",
                                                payment);
                        } else {
                                String errorMsg = payment != null ? payment.getErrorMessage()
                                                : "Unknown error occurred";
                                return new ErrorResponse(
                                                ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                                "Payment creation failed",
                                                errorMsg);
                        }

                } catch (IllegalArgumentException e) {
                        log.warn("Invalid payment creation request: {}", e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "Payment creation failed",
                                        e.getMessage());
                } catch (Exception e) {
                        log.error("Error creating payment for upgrade: {}", e.getMessage(), e);
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "Payment creation failed",
                                        "An error occurred while creating payment for your upgrade: " + e.getMessage());
                }
        }
}
