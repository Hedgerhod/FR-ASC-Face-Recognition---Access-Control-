package com.fracs.payment_service.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.fracs.payment_service.model.TransactionDTO;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.entities.PaymentTransaction;

@Service
@Slf4j
public class TransactionService {

    @Autowired
    private com.fracs.payment_service.repositories.CachedPaymentTransactionRepository cachedPaymentTransactionRepository;

    @Autowired
    private IPayPalService payPalService;

    /**
     * Get payment transactions for a customer with COMPLETED and PENDING status
     * 
     * @param customerId the customer ID
     * @return List of TransactionDTO objects
     */
    public List<TransactionDTO> getCustomerTransactions(Integer customerId) {
        // Get transactions with COMPLETED and PENDING status from cached repository
        List<PaymentTransaction> transactions = cachedPaymentTransactionRepository
                .findByCustomerIdOrderByCreatedAtDescCached(customerId);

        // Convert to DTOs
        List<TransactionDTO> transactionDTOs = transactions.stream()
                .map(this::convertToTransactionDTO)
                .collect(Collectors.toList());

        log.info("Retrieved {} transactions for customer {}", transactionDTOs.size(), customerId);
        return transactionDTOs;
    }

    /**
     * Get payment transactions for a customer with pagination, search, filter and
     * sort
     * Returns transactions with COMPLETED and PENDING status only
     * 
     * @param customerId    the customer ID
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
     * @return Page of TransactionDTO objects
     */
    public Page<TransactionDTO> getCustomerTransactions(
            Integer customerId, Pageable pageable, String search, String status,
            String paymentMethod, String currency, String packageName,
            String startDate, String endDate, Double minAmount, Double maxAmount) {

        // Get paginated transactions with filters from cached repository
        Page<PaymentTransaction> transactionPage = cachedPaymentTransactionRepository
                .findByCustomerIdAndStatusInCompletedPendingWithFiltersCached(
                        customerId, pageable, search, status, paymentMethod,
                        currency, packageName, startDate, endDate, minAmount, maxAmount);

        // Convert to DTOs
        Page<TransactionDTO> transactionDTOPage = transactionPage.map(this::convertToTransactionDTO);

        log.info("Retrieved {} transactions (page {}/{}) for customer {} with filters",
                transactionDTOPage.getNumberOfElements(),
                transactionDTOPage.getNumber() + 1,
                transactionDTOPage.getTotalPages(),
                customerId);

        return transactionDTOPage;
    }

    /**
     * Convert PaymentTransaction entity to TransactionDTO
     * 
     * @param transaction the PaymentTransaction entity
     * @return TransactionDTO with essential information
     */
    public TransactionDTO convertToTransactionDTO(PaymentTransaction transaction) {
        TransactionDTO.TransactionDTOBuilder builder = TransactionDTO.builder()
                .id(transaction.getId())
                .type(transaction.getType())
                .status(transaction.getStatus())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .description(transaction.getDescription())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .customerPackageId(
                        transaction.getCustomerPackage() != null ? transaction.getCustomerPackage().getId() : null)
                .packageName(getPackageName(transaction))
                .paymentGatewayId(transaction.getPaymentGatewayId())
                .transactionId(transaction.getTransactionId());

        // Add approval URL for PENDING transactions
        if ("PENDING".equals(transaction.getStatus()) && transaction.getPaymentGatewayId() != null) {
            String approvalUrl = payPalService.getApprovalUrlByPaymentId(transaction.getPaymentGatewayId());
            builder.approvalUrl(approvalUrl);
        }

        return builder.build();
    }

    /**
     * Helper method to safely get package name from transaction
     * 
     * @param transaction the PaymentTransaction entity
     * @return package name or null if not available
     */
    private String getPackageName(PaymentTransaction transaction) {
        try {
            if (transaction.getCustomerPackage() != null &&
                    transaction.getCustomerPackage().getPackageID() != null &&
                    transaction.getCustomerPackage().getPackageID().getPackageType() != null) {
                return transaction.getCustomerPackage().getPackageID().getPackageType().getPackageName();
            }
        } catch (Exception e) {
            log.warn("Could not retrieve package name for transaction {}: {}", transaction.getId(), e.getMessage());
        }
        return null;
    }
}
