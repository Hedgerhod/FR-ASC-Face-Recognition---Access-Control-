package vn.edu.fpt.model.entities;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "PaymentTransactions")
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID", nullable = false)
    private String id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CustomerID", nullable = false)
    private Customer customer;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CustomerPackageID", nullable = false)
    private CustomerPackage customerPackage;

    @Size(max = 255)
    @Column(name = "PaymentGatewayID")
    private String paymentGatewayId;

    @Size(max = 255)
    @Column(name = "TransactionID")
    private String transactionId; // Sale ID từ PayPal để dùng cho refund

    @NotNull
    @Size(max = 50)
    @Column(name = "Type", nullable = false)
    private String type; // register, upgrade, renewal, refund

    @NotNull
    @Size(max = 50)
    @Column(name = "Status", nullable = false)
    private String status; // pending, success, failed, refunded

    @NotNull
    @Column(name = "Amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal amount;

    @Size(max = 3)
    @Column(name = "Currency")
    private String currency = "VND";

    @Column(name = "Description")
    private String description;

    @Column(name = "CreatedAt")
    private Instant createdAt = Instant.now();

    @Column(name = "UpdatedAt")
    private Instant updatedAt = Instant.now();
}