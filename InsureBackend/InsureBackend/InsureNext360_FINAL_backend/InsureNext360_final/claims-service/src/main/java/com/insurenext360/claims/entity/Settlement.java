package com.insurenext360.claims.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity
@Table(name = "settlements")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Settlement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long claimId;
    @Column(nullable = false)
    private BigDecimal amountApproved;
    private String approvedBy;
    @Column(nullable = false)
    private LocalDate settlementDate;
    private String remarks;
    private String paymentReference;
    @Enumerated(EnumType.STRING)
    private SettlementStatus status;
    @Column(updatable = false)
    private LocalDateTime createdAt;
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) status = SettlementStatus.PENDING;
    }
    public enum SettlementStatus {
        PENDING, PROCESSING, PAID, CANCELLED
    }
}
