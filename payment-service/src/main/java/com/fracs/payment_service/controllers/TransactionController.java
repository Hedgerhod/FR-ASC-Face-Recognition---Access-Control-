package com.fracs.payment_service.controllers;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import com.fracs.payment_service.commons.enums.ErrorCode;
import com.fracs.payment_service.commons.enums.SuccessCode;
import com.fracs.payment_service.model.TransactionDTO;
import com.fracs.payment_service.services.TransactionService;
import com.fracs.payment_service.services.UserService;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.PageResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@Slf4j
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private UserService userService;

    @Autowired
    private TransactionService transactionService;

    /**
     * Get payment transactions for the current user's customer with pagination,
     * search, filter and sort
     * Returns transactions with COMPLETED and PENDING status only
     * 
     * @param userId        the user ID from X-User-Id header
     * @param pageable      pagination information
     * @param search        general search term
     * @param status        filter by transaction status
     * @param paymentMethod filter by payment method
     * @param currency      filter by currency
     * @param packageName   filter by package name
     * @param startDate     filter by start date (yyyy-MM-dd)
     * @param endDate       filter by end date (yyyy-MM-dd)
     * @param minAmount     filter by minimum amount
     * @param maxAmount     filter by maximum amount
     * @param sortBy        custom sort field
     * @param sortDir       custom sort direction (asc/desc)
     * @return BaseResponse containing PageResponse of TransactionDTO objects
     */
    @GetMapping
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse getCustomerTransactions(
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String paymentMethod,
            @RequestParam(required = false) String currency,
            @RequestParam(required = false) String packageName,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Double minAmount,
            @RequestParam(required = false) Double maxAmount,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir) {
        try {
            if (userId == null || userId.trim().isEmpty()) {
                return new ErrorResponse(ErrorCode.USER_ID_REQUIRED.getCode(),
                        ErrorCode.USER_ID_REQUIRED.getMessage(),
                        ErrorCode.USER_ID_REQUIRED.getMessage());
            }

            UUID userUUID;
            try {
                userUUID = UUID.fromString(userId);
            } catch (IllegalArgumentException e) {
                return new ErrorResponse(ErrorCode.INVALID_USER_ID_FORMAT.getCode(),
                        ErrorCode.INVALID_USER_ID_FORMAT.getMessage(),
                        ErrorCode.INVALID_USER_ID_FORMAT.getMessage());
            }

            // Get customer information from user service
            CustomerDTO customer = userService.getCustomerByUserId(userUUID);
            if (customer == null) {
                return new ErrorResponse(ErrorCode.CUSTOMER_NOT_FOUND.getCode(),
                        ErrorCode.CUSTOMER_NOT_FOUND.getMessage(),
                        ErrorCode.CUSTOMER_NOT_FOUND.getMessage());
            }

            Integer customerId = customer.getId();

            // Handle custom sorting if provided
            if (sortBy != null && !sortBy.isEmpty()) {
                Sort.Direction direction = Sort.Direction.ASC;
                if (sortDir != null && sortDir.equalsIgnoreCase("desc")) {
                    direction = Sort.Direction.DESC;
                }
                Sort sort = Sort.by(direction, sortBy);
                pageable = org.springframework.data.domain.PageRequest.of(
                        pageable.getPageNumber(),
                        pageable.getPageSize(),
                        sort);
            }

            // Get transactions using transaction service with pagination and filters
            Page<TransactionDTO> transactionPage = transactionService.getCustomerTransactions(
                    customerId, pageable, search, status, paymentMethod, currency,
                    packageName, startDate, endDate, minAmount, maxAmount);

            PageResponse<TransactionDTO> response = PageResponse.from(transactionPage);

            log.info("Retrieved {} transactions (page {}/{}) for user {} (customer {})",
                    transactionPage.getNumberOfElements(),
                    transactionPage.getNumber() + 1,
                    transactionPage.getTotalPages(),
                    userId, customerId);

            return new SuccessResponse(SuccessCode.TRANSACTIONS_RETRIEVED.getCode(),
                    SuccessCode.TRANSACTIONS_RETRIEVED.getMessage(),
                    response);

        } catch (Exception e) {
            log.error("Error getting transactions for user {}: {}", userId, e.getMessage(), e);
            return new ErrorResponse(ErrorCode.INTERNAL_SERVER_ERROR.getCode(),
                    ErrorCode.INTERNAL_SERVER_ERROR.getMessage(),
                    "Failed to retrieve transactions");
        }
    }
}
