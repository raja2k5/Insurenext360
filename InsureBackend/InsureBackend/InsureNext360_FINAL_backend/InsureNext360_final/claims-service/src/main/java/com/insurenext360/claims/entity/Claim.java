package com.insurenext360.claims.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity
@Table(name = "claims")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Claim {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String claimNumber;
    @Column(nullable = false)
    private Long policyId;
    @Column(nullable = false)
    private Long customerId;
    private Long assignedAdjusterId;
    @Column(nullable = false)
    private Long submittedByUserId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimType claimType;
    @Column(nullable = false)
    private LocalDate claimDate;
    private String incidentDescription;
    private String documentPath;
    @Column(nullable = false)
    private BigDecimal amountRequested;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status;
    private String rejectionReason;
    private LocalDateTime deletedAt;
    private String deletedBy;
    @Column(updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) status = ClaimStatus.SUBMITTED;
        if (claimNumber == null) claimNumber = "CLM-" + System.currentTimeMillis();
    }
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    public enum ClaimType {
        ACCIDENT, THEFT, FIRE, NATURAL_DISASTER, HEALTH, DEATH,
        PROPERTY_DAMAGE, LIABILITY, TRAVEL, OTHER
    }
    public enum ClaimStatus {
        SUBMITTED, UNDER_REVIEW, DOCUMENTS_REQUIRED, APPROVED, REJECTED, SETTLED, CLOSED
    }
}
