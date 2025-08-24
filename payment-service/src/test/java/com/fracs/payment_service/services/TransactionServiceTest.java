package com.fracs.payment_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.fracs.payment_service.model.TransactionDTO;
import com.fracs.payment_service.repositories.CachedPaymentTransactionRepository;

import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.Package;
import vn.edu.fpt.model.entities.PackageType;
import vn.edu.fpt.model.entities.PaymentTransaction;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

  @Mock
  private CachedPaymentTransactionRepository cachedPaymentTransactionRepository;

  @Mock
  private IPayPalService payPalService;

  @InjectMocks
  private TransactionService transactionService;

  private Customer mockCustomer;
  private CustomerPackage mockCustomerPackage;
  private Package mockPackage;
  private PackageType mockPackageType;
  private PaymentTransaction testTransaction1;
  private PaymentTransaction testTransaction2;

  @BeforeEach
  void setUp() {
    // Setup mock customer using traditional setters
    mockCustomer = new Customer();
    mockCustomer.setId(123);

    // Setup mock package type
    mockPackageType = new PackageType();
    mockPackageType.setId(1);
    mockPackageType.setPackageName("Premium Plan");

    // Setup mock package
    mockPackage = new Package();
    mockPackage.setId(456);
    mockPackage.setPackageType(mockPackageType);

    // Setup mock customer package
    mockCustomerPackage = new CustomerPackage();
    mockCustomerPackage.setId(789);
    mockCustomerPackage.setCustomerID(mockCustomer);
    mockCustomerPackage.setPackageID(mockPackage);

    // Setup test transactions
    testTransaction1 = new PaymentTransaction();
    testTransaction1.setId("txn_001");
    testTransaction1.setCustomer(mockCustomer);
    testTransaction1.setCustomerPackage(mockCustomerPackage);
    testTransaction1.setPaymentGatewayId("paypal_12345");
    testTransaction1.setTransactionId("sale_67890");
    testTransaction1.setType("purchase");
    testTransaction1.setStatus("COMPLETED");
    testTransaction1.setAmount(BigDecimal.valueOf(99.99));
    testTransaction1.setCurrency("VND");
    testTransaction1.setDescription("Premium plan purchase");
    testTransaction1.setCreatedAt(Instant.now().minusSeconds(86400));
    testTransaction1.setUpdatedAt(Instant.now().minusSeconds(86400));

    testTransaction2 = new PaymentTransaction();
    testTransaction2.setId("txn_002");
    testTransaction2.setCustomer(mockCustomer);
    testTransaction2.setCustomerPackage(mockCustomerPackage);
    testTransaction2.setPaymentGatewayId("paypal_54321");
    testTransaction2.setTransactionId("sale_09876");
    testTransaction2.setType("renewal");
    testTransaction2.setStatus("PENDING");
    testTransaction2.setAmount(BigDecimal.valueOf(49.99));
    testTransaction2.setCurrency("VND");
    testTransaction2.setDescription("Plan renewal");
    testTransaction2.setCreatedAt(Instant.now());
    testTransaction2.setUpdatedAt(Instant.now());
  }

  @Test
  void testGetCustomerTransactions_Simple_Success() {
    // Arrange
    Integer customerId = 123;
    List<PaymentTransaction> transactions = Arrays.asList(testTransaction1, testTransaction2);

    when(cachedPaymentTransactionRepository.findByCustomerIdOrderByCreatedAtDescCached(customerId))
        .thenReturn(transactions);

    // Act
    List<TransactionDTO> result = transactionService.getCustomerTransactions(customerId);

    // Assert
    assertNotNull(result);
    assertEquals(2, result.size());

    TransactionDTO firstDto = result.get(0);
    assertEquals("txn_001", firstDto.getId());
    assertEquals("purchase", firstDto.getType());
    assertEquals("COMPLETED", firstDto.getStatus());
    assertEquals(0, BigDecimal.valueOf(99.99).compareTo(firstDto.getAmount()));
    assertEquals("Premium Plan", firstDto.getPackageName());

    verify(cachedPaymentTransactionRepository).findByCustomerIdOrderByCreatedAtDescCached(customerId);
  }

  @Test
  void testGetCustomerTransactions_WithPagination_Success() {
    // Arrange
    Integer customerId = 123;
    Pageable pageable = PageRequest.of(0, 10);
    List<PaymentTransaction> transactions = Arrays.asList(testTransaction1, testTransaction2);
    Page<PaymentTransaction> transactionPage = new PageImpl<>(transactions, pageable, 2);

    when(cachedPaymentTransactionRepository.findByCustomerIdAndStatusInCompletedPendingWithFiltersCached(
        eq(customerId), eq(pageable), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(),
        isNull()))
        .thenReturn(transactionPage);

    // Act
    Page<TransactionDTO> result = transactionService.getCustomerTransactions(
        customerId, pageable, null, null, null, null, null, null, null, null, null);

    // Assert
    assertNotNull(result);
    assertEquals(2, result.getTotalElements());
    assertEquals(2, result.getContent().size());

    TransactionDTO firstDto = result.getContent().get(0);
    assertEquals("txn_001", firstDto.getId());
    assertEquals("Premium Plan", firstDto.getPackageName());

    verify(cachedPaymentTransactionRepository).findByCustomerIdAndStatusInCompletedPendingWithFiltersCached(
        eq(customerId), eq(pageable), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(),
        isNull());
  }

  @Test
  void testGetCustomerTransactions_WithFilters_Success() {
    // Arrange
    Integer customerId = 123;
    Pageable pageable = PageRequest.of(0, 10);
    String status = "COMPLETED";
    String search = "Premium";
    List<PaymentTransaction> transactions = Arrays.asList(testTransaction1);
    Page<PaymentTransaction> transactionPage = new PageImpl<>(transactions, pageable, 1);

    when(cachedPaymentTransactionRepository.findByCustomerIdAndStatusInCompletedPendingWithFiltersCached(
        eq(customerId), eq(pageable), eq(search), eq(status), isNull(), isNull(), isNull(), isNull(), isNull(),
        isNull(), isNull()))
        .thenReturn(transactionPage);

    // Act
    Page<TransactionDTO> result = transactionService.getCustomerTransactions(
        customerId, pageable, search, status, null, null, null, null, null, null, null);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    assertEquals(1, result.getContent().size());

    TransactionDTO dto = result.getContent().get(0);
    assertEquals("COMPLETED", dto.getStatus());
    assertEquals("txn_001", dto.getId());

    verify(cachedPaymentTransactionRepository).findByCustomerIdAndStatusInCompletedPendingWithFiltersCached(
        eq(customerId), eq(pageable), eq(search), eq(status), isNull(), isNull(), isNull(), isNull(), isNull(),
        isNull(), isNull());
  }

  @Test
  void testGetCustomerTransactions_EmptyResult() {
    // Arrange
    Integer customerId = 999;
    List<PaymentTransaction> emptyTransactions = Collections.emptyList();

    when(cachedPaymentTransactionRepository.findByCustomerIdOrderByCreatedAtDescCached(customerId))
        .thenReturn(emptyTransactions);

    // Act
    List<TransactionDTO> result = transactionService.getCustomerTransactions(customerId);

    // Assert
    assertNotNull(result);
    assertTrue(result.isEmpty());

    verify(cachedPaymentTransactionRepository).findByCustomerIdOrderByCreatedAtDescCached(customerId);
  }

  @Test
  void testConvertToTransactionDTO_WithPackageName() {
    // Arrange
    PaymentTransaction transaction = testTransaction1;

    // Act
    TransactionDTO result = transactionService.convertToTransactionDTO(transaction);

    // Assert
    assertNotNull(result);
    assertEquals("txn_001", result.getId());
    assertEquals("purchase", result.getType());
    assertEquals("COMPLETED", result.getStatus());
    assertEquals(0, BigDecimal.valueOf(99.99).compareTo(result.getAmount()));
    assertEquals("VND", result.getCurrency());
    assertEquals("Premium plan purchase", result.getDescription());
    assertEquals(Integer.valueOf(789), result.getCustomerPackageId());
    assertEquals("Premium Plan", result.getPackageName());
    assertEquals("paypal_12345", result.getPaymentGatewayId());
    assertEquals("sale_67890", result.getTransactionId());
    assertNotNull(result.getCreatedAt());
    assertNotNull(result.getUpdatedAt());
    assertNull(result.getApprovalUrl()); // Not PENDING status
  }

  @Test
  void testConvertToTransactionDTO_WithPendingStatus() {
    // Arrange
    PaymentTransaction pendingTransaction = testTransaction2;
    String approvalUrl = "https://paypal.com/approve/12345";

    when(payPalService.getApprovalUrlByPaymentId("paypal_54321"))
        .thenReturn(approvalUrl);

    // Act
    TransactionDTO result = transactionService.convertToTransactionDTO(pendingTransaction);

    // Assert
    assertNotNull(result);
    assertEquals("txn_002", result.getId());
    assertEquals("PENDING", result.getStatus());
    assertEquals("renewal", result.getType());
    assertEquals(approvalUrl, result.getApprovalUrl());

    verify(payPalService).getApprovalUrlByPaymentId("paypal_54321");
  }

  @Test
  void testConvertToTransactionDTO_WithoutPackage() {
    // Arrange
    PaymentTransaction transactionWithoutPackage = new PaymentTransaction();
    transactionWithoutPackage.setId("txn_003");
    transactionWithoutPackage.setCustomer(mockCustomer);
    transactionWithoutPackage.setCustomerPackage(null); // No package
    transactionWithoutPackage.setPaymentGatewayId("paypal_99999");
    transactionWithoutPackage.setTransactionId("sale_11111");
    transactionWithoutPackage.setType("refund");
    transactionWithoutPackage.setStatus("COMPLETED");
    transactionWithoutPackage.setAmount(BigDecimal.valueOf(25.00));
    transactionWithoutPackage.setCurrency("VND");
    transactionWithoutPackage.setDescription("Refund transaction");
    transactionWithoutPackage.setCreatedAt(Instant.now());
    transactionWithoutPackage.setUpdatedAt(Instant.now());

    // Act
    TransactionDTO result = transactionService.convertToTransactionDTO(transactionWithoutPackage);

    // Assert
    assertNotNull(result);
    assertEquals("txn_003", result.getId());
    assertEquals("refund", result.getType());
    assertEquals("COMPLETED", result.getStatus());
    assertEquals(0, BigDecimal.valueOf(25.00).compareTo(result.getAmount()));
    assertNull(result.getCustomerPackageId());
    assertNull(result.getPackageName());
  }

  @Test
  void testConvertToTransactionDTO_HandlesNullFields() {
    // Arrange
    PaymentTransaction minimalTransaction = new PaymentTransaction();
    minimalTransaction.setId("txn_minimal");
    minimalTransaction.setCustomer(mockCustomer);
    minimalTransaction.setType("test");
    minimalTransaction.setStatus("COMPLETED");
    minimalTransaction.setAmount(BigDecimal.valueOf(10.00));
    minimalTransaction.setCreatedAt(Instant.now());
    minimalTransaction.setUpdatedAt(Instant.now());

    // Act
    TransactionDTO result = transactionService.convertToTransactionDTO(minimalTransaction);

    // Assert
    assertNotNull(result);
    assertEquals("txn_minimal", result.getId());
    assertEquals("test", result.getType());
    assertEquals("COMPLETED", result.getStatus());
    assertEquals(0, BigDecimal.valueOf(10.00).compareTo(result.getAmount()));
    assertNull(result.getCustomerPackageId());
    assertNull(result.getPackageName());
    assertNull(result.getPaymentGatewayId());
    assertNull(result.getTransactionId());
    assertNull(result.getApprovalUrl());
  }

  @Test
  void testGetPackageName_WithCompletePackageStructure() {
    // This tests the private getPackageName method indirectly through
    // convertToTransactionDTO
    // Arrange
    PaymentTransaction transaction = testTransaction1;

    // Act
    TransactionDTO result = transactionService.convertToTransactionDTO(transaction);

    // Assert
    assertEquals("Premium Plan", result.getPackageName());
  }

  @Test
  void testGetPackageName_WithNullPackageType() {
    // Arrange
    Package packageWithoutType = new Package();
    packageWithoutType.setId(999);
    packageWithoutType.setPackageType(null); // Null package type

    CustomerPackage customerPackageWithoutType = new CustomerPackage();
    customerPackageWithoutType.setId(888);
    customerPackageWithoutType.setCustomerID(mockCustomer);
    customerPackageWithoutType.setPackageID(packageWithoutType);

    PaymentTransaction transactionWithNullPackageType = new PaymentTransaction();
    transactionWithNullPackageType.setId("txn_null_type");
    transactionWithNullPackageType.setCustomer(mockCustomer);
    transactionWithNullPackageType.setCustomerPackage(customerPackageWithoutType);
    transactionWithNullPackageType.setType("test");
    transactionWithNullPackageType.setStatus("COMPLETED");
    transactionWithNullPackageType.setAmount(BigDecimal.valueOf(50.00));
    transactionWithNullPackageType.setCreatedAt(Instant.now());
    transactionWithNullPackageType.setUpdatedAt(Instant.now());

    // Act
    TransactionDTO result = transactionService.convertToTransactionDTO(transactionWithNullPackageType);

    // Assert
    assertNotNull(result);
    assertNull(result.getPackageName()); // Should handle null gracefully
    assertEquals(Integer.valueOf(888), result.getCustomerPackageId());
  }

  @Test
  void testHandleRepositoryException() {
    // Arrange
    Integer customerId = 123;

    when(cachedPaymentTransactionRepository.findByCustomerIdOrderByCreatedAtDescCached(customerId))
        .thenThrow(new RuntimeException("Database connection error"));

    // Act & Assert
    assertThrows(RuntimeException.class, () -> {
      transactionService.getCustomerTransactions(customerId);
    });

    verify(cachedPaymentTransactionRepository).findByCustomerIdOrderByCreatedAtDescCached(customerId);
  }

  @Test
  void testWithAmountFilters() {
    // Arrange
    Integer customerId = 123;
    Pageable pageable = PageRequest.of(0, 10);
    Double minAmount = 50.0;
    Double maxAmount = 100.0;
    List<PaymentTransaction> transactions = Arrays.asList(testTransaction1);
    Page<PaymentTransaction> transactionPage = new PageImpl<>(transactions, pageable, 1);

    when(cachedPaymentTransactionRepository.findByCustomerIdAndStatusInCompletedPendingWithFiltersCached(
        eq(customerId), eq(pageable), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(),
        eq(minAmount), eq(maxAmount)))
        .thenReturn(transactionPage);

    // Act
    Page<TransactionDTO> result = transactionService.getCustomerTransactions(
        customerId, pageable, null, null, null, null, null, null, null, minAmount, maxAmount);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    assertTrue(result.getContent().get(0).getAmount().compareTo(BigDecimal.valueOf(minAmount)) >= 0);
    assertTrue(result.getContent().get(0).getAmount().compareTo(BigDecimal.valueOf(maxAmount)) <= 0);

    verify(cachedPaymentTransactionRepository).findByCustomerIdAndStatusInCompletedPendingWithFiltersCached(
        eq(customerId), eq(pageable), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(),
        eq(minAmount), eq(maxAmount));
  }

  @Test
  void testWithDateFilters() {
    // Arrange
    Integer customerId = 123;
    Pageable pageable = PageRequest.of(0, 10);
    String startDate = "2024-01-01";
    String endDate = "2024-12-31";
    List<PaymentTransaction> transactions = Arrays.asList(testTransaction1, testTransaction2);
    Page<PaymentTransaction> transactionPage = new PageImpl<>(transactions, pageable, 2);

    when(cachedPaymentTransactionRepository.findByCustomerIdAndStatusInCompletedPendingWithFiltersCached(
        eq(customerId), eq(pageable), isNull(), isNull(), isNull(), isNull(), isNull(), eq(startDate), eq(endDate),
        isNull(), isNull()))
        .thenReturn(transactionPage);

    // Act
    Page<TransactionDTO> result = transactionService.getCustomerTransactions(
        customerId, pageable, null, null, null, null, null, startDate, endDate, null, null);

    // Assert
    assertNotNull(result);
    assertEquals(2, result.getTotalElements());

    verify(cachedPaymentTransactionRepository).findByCustomerIdAndStatusInCompletedPendingWithFiltersCached(
        eq(customerId), eq(pageable), isNull(), isNull(), isNull(), isNull(), isNull(), eq(startDate), eq(endDate),
        isNull(), isNull());
  }

  @Test
  void testConvertToTransactionDTO_WithComplexPackageStructure() {
    // Arrange - Test complete package hierarchy
    PackageType detailedPackageType = new PackageType();
    detailedPackageType.setId(2);
    detailedPackageType.setPackageName("Enterprise Plan");

    Package detailedPackage = new Package();
    detailedPackage.setId(500);
    detailedPackage.setPackageType(detailedPackageType);

    Customer detailedCustomer = new Customer();
    detailedCustomer.setId(456);

    CustomerPackage detailedCustomerPackage = new CustomerPackage();
    detailedCustomerPackage.setId(999);
    detailedCustomerPackage.setCustomerID(detailedCustomer);
    detailedCustomerPackage.setPackageID(detailedPackage);

    PaymentTransaction complexTransaction = new PaymentTransaction();
    complexTransaction.setId("txn_complex");
    complexTransaction.setCustomer(detailedCustomer);
    complexTransaction.setCustomerPackage(detailedCustomerPackage);
    complexTransaction.setType("upgrade");
    complexTransaction.setStatus("COMPLETED");
    complexTransaction.setAmount(BigDecimal.valueOf(199.99));
    complexTransaction.setCurrency("USD");
    complexTransaction.setDescription("Upgrade to Enterprise");
    complexTransaction.setCreatedAt(Instant.now());
    complexTransaction.setUpdatedAt(Instant.now());

    // Act
    TransactionDTO result = transactionService.convertToTransactionDTO(complexTransaction);

    // Assert
    assertNotNull(result);
    assertEquals("txn_complex", result.getId());
    assertEquals("upgrade", result.getType());
    assertEquals("COMPLETED", result.getStatus());
    assertEquals(0, BigDecimal.valueOf(199.99).compareTo(result.getAmount()));
    assertEquals("USD", result.getCurrency());
    assertEquals("Upgrade to Enterprise", result.getDescription());
    assertEquals(Integer.valueOf(999), result.getCustomerPackageId());
    assertEquals("Enterprise Plan", result.getPackageName());
  }

  @Test
  void testWithAllFilters() {
    // Arrange
    Integer customerId = 123;
    Pageable pageable = PageRequest.of(0, 5);
    String search = "premium";
    String status = "COMPLETED";
    String paymentMethod = "paypal";
    String currency = "VND";
    String packageName = "Premium Plan";
    String startDate = "2024-01-01";
    String endDate = "2024-12-31";
    Double minAmount = 50.0;
    Double maxAmount = 150.0;

    List<PaymentTransaction> transactions = Arrays.asList(testTransaction1);
    Page<PaymentTransaction> transactionPage = new PageImpl<>(transactions, pageable, 1);

    when(cachedPaymentTransactionRepository.findByCustomerIdAndStatusInCompletedPendingWithFiltersCached(
        eq(customerId), eq(pageable), eq(search), eq(status), eq(paymentMethod),
        eq(currency), eq(packageName), eq(startDate), eq(endDate), eq(minAmount), eq(maxAmount)))
        .thenReturn(transactionPage);

    // Act
    Page<TransactionDTO> result = transactionService.getCustomerTransactions(
        customerId, pageable, search, status, paymentMethod, currency, packageName,
        startDate, endDate, minAmount, maxAmount);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    assertEquals(1, result.getContent().size());

    TransactionDTO dto = result.getContent().get(0);
    assertEquals("COMPLETED", dto.getStatus());
    assertEquals("VND", dto.getCurrency());
    assertTrue(dto.getAmount().compareTo(BigDecimal.valueOf(minAmount)) >= 0);

    verify(cachedPaymentTransactionRepository).findByCustomerIdAndStatusInCompletedPendingWithFiltersCached(
        eq(customerId), eq(pageable), eq(search), eq(status), eq(paymentMethod),
        eq(currency), eq(packageName), eq(startDate), eq(endDate), eq(minAmount), eq(maxAmount));
  }
}
