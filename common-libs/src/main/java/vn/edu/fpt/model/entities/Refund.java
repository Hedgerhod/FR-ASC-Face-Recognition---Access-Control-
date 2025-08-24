package vn.edu.fpt.model.entities;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "Refunds")
public class Refund {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID", nullable = false)
    private String id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PaymentTransactionID", nullable = false)
    private PaymentTransaction paymentTransaction;

    @NotNull
    @Column(name = "Amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "Reason")
    private String reason;

    @Column(name = "RefundedAt")
    private Instant refundedAt = Instant.now();
}