package com.insurenext360.payment.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity
@Table(name = "payments")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String transactionId;
    @Column(nullable = false)
    private Long invoiceId;
    @Column(nullable = false)
    private Long customerId;
    @Column(nullable = false)
    private BigDecimal amount;
    @Column(nullable = false)
    private LocalDate paymentDate;
    @Enumerated(EnumType.STRING)
    private PaymentMethod method;
    @Enumerated(EnumType.STRING)
    private PaymentStatus status;
    private String gatewayReference;
    private String remarks;
    private LocalDateTime deletedAt;
    private String deletedBy;
    @Column(updatable = false)
    private LocalDateTime createdAt;
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) status = PaymentStatus.PENDING;
        if (transactionId == null) transactionId = "TXN-" + System.currentTimeMillis();
    }
    public enum PaymentMethod {
        ONLINE_BANKING, CREDIT_CARD, DEBIT_CARD, UPI, NEFT, RTGS, CHEQUE, CASH
    }
    public enum PaymentStatus {
        PENDING, SUCCESS, FAILED, REFUNDED, CANCELLED
    }
}
