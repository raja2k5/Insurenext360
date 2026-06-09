package com.insurenext360.policy.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity
@Table(name = "policies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Policy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 50)
    private String policyNumber;
    @Column(nullable = false)
    private Long customerId;
    private Long agentId;
    @Column(nullable = false)
    private Long createdByUserId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(50)")
    private PolicyType policyType;
    @Column(nullable = false)
    private BigDecimal coverageAmount;
    @Column(nullable = false)
    private BigDecimal premiumAmount;
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "VARCHAR(20)")
    private PremiumFrequency premiumFrequency;
    @Column(nullable = false)
    private LocalDate startDate;
    @Column(nullable = false)
    private LocalDate endDate;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(50)")
    private PolicyStatus status;
    @Column(length = 255)
    private String description;
    @Column(length = 255)
    private String termsAndConditions;
    @Column(name = "underwriter_approval_signature", length = 50)
    private String underwriterApprovalSignature;
    @Column(name = "approved_by_underwriter_id")
    private Long approvedByUnderwriterId;
    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;
    @Column(updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) status = PolicyStatus.DRAFT;
        if (policyNumber == null) policyNumber = "POL-" + System.currentTimeMillis();
    }
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    public enum PolicyType {
        HEALTH_INSURANCE("Health Insurance",  5000, 500000,  true),   
        LIFE_INSURANCE(  "Life Insurance",    8000, 1000000, true),   
        VEHICLE_INSURANCE("Vehicle Insurance",3000, 200000,  false),  
        TRAVEL_INSURANCE( "Travel Insurance", 2000, 100000,  false);  
        private final String  displayName;
        private final double  defaultPremium;
        private final double  defaultCoverage;
        private final boolean requiresUnderwriterApproval;
        PolicyType(String displayName, double defaultPremium,
                   double defaultCoverage, boolean requiresUnderwriterApproval) {
            this.displayName                 = displayName;
            this.defaultPremium              = defaultPremium;
            this.defaultCoverage             = defaultCoverage;
            this.requiresUnderwriterApproval = requiresUnderwriterApproval;
        }
        public String  getDisplayName()               { return displayName; }
        public BigDecimal getDefaultPremium()          { return BigDecimal.valueOf(defaultPremium); }
        public BigDecimal getDefaultCoverage()         { return BigDecimal.valueOf(defaultCoverage); }
        public boolean requiresUnderwriterApproval()  { return requiresUnderwriterApproval; }
    }
    public enum PolicyStatus {
        DRAFT, PENDING_REVIEW, PENDING_PAYMENT, ACTIVE, EXPIRED, CANCELLED, SUSPENDED, UNDER_REVIEW
    }
    public enum PremiumFrequency {
        MONTHLY, QUARTERLY, HALF_YEARLY, ANNUALLY
    }
}
