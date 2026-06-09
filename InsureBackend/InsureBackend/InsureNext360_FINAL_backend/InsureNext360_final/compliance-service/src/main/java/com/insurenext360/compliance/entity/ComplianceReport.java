package com.insurenext360.compliance.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity
@Table(name = "compliance_reports")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ComplianceReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String reportNumber;
    @Enumerated(EnumType.STRING)
    private ReportType reportType;
    @Column(columnDefinition = "TEXT")
    private String scope;
    @Column(columnDefinition = "TEXT")
    private String metrics;
    private LocalDate periodFrom;
    private LocalDate periodTo;
    private Long generatedBy;
    @Enumerated(EnumType.STRING)
    private ReportStatus status;
    @Column(updatable = false)
    private LocalDateTime generatedDate;
    @PrePersist
    protected void onCreate() {
        generatedDate = LocalDateTime.now();
        if (status == null) status = ReportStatus.GENERATED;
        if (reportNumber == null) reportNumber = "RPT-" + System.currentTimeMillis();
    }
    public enum ReportType {
        IRDAI_QUARTERLY, IRDAI_ANNUAL, GDPR_COMPLIANCE,
        CLAIMS_ANALYSIS, PREMIUM_COLLECTION, POLICY_SUMMARY,
        AUDIT_SUMMARY, KPI_REPORT, CUSTOM
    }
    public enum ReportStatus {
        GENERATED, SUBMITTED, APPROVED, ARCHIVED
    }
}
