package com.insurenext360.analytics.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity
@Table(name = "kpi_reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KpiReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String reportNumber;
    @Column(name = "kpi_name")
    private String kpiName;
    @Enumerated(EnumType.STRING)
    private ReportScope scope;
    @Column(columnDefinition = "TEXT")
    private String metrics;
    private LocalDate periodFrom;
    private LocalDate periodTo;
    private Long generatedBy;
    @Column(updatable = false)
    private LocalDateTime generatedDate;
    @PrePersist
    protected void onCreate() {
        generatedDate = LocalDateTime.now();
        if (reportNumber == null)
            reportNumber = "KPI-" + System.currentTimeMillis();
        if (kpiName == null)
            kpiName = scope != null ? scope.name() + " KPI Report" : "KPI Report";
    }
    public enum ReportScope {
        DAILY, WEEKLY, MONTHLY, QUARTERLY, ANNUAL, CUSTOM
    }
}
