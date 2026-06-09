package com.insurenext360.analytics.dto;
import com.insurenext360.analytics.entity.KpiReport;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
public class AnalyticsDto {
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class KpiDashboardResponse {
        private long totalPolicies;
        private long activePolicies;
        private long expiredPolicies;
        private long cancelledPolicies;
        private long totalCustomers;
        private long verifiedKycCustomers;
        private long totalClaims;
        private long pendingClaims;
        private long approvedClaims;
        private long rejectedClaims;
        private long settledClaims;
        private BigDecimal totalPremiumCollected;
        private BigDecimal totalClaimsPaid;
        private double claimRatio;
        private double settlementRate;
        private String generatedAt;
    }
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PolicyAnalyticsResponse {
        private long totalPolicies;
        private long activePolicies;
        private long expiredPolicies;
        private long cancelledPolicies;
        private long pendingPolicies;
        private Map<String, Long> policiesByType;
        private BigDecimal totalCoverageAmount;
        private BigDecimal totalPremiumAmount;
        private String generatedAt;
    }
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ClaimsAnalyticsResponse {
        private long totalClaims;
        private long submittedClaims;
        private long underReviewClaims;
        private long approvedClaims;
        private long rejectedClaims;
        private long settledClaims;
        private long closedClaims;
        private Map<String, Long> claimsByType;
        private BigDecimal totalAmountRequested;
        private BigDecimal totalAmountApproved;
        private double approvalRate;
        private double rejectionRate;
        private String generatedAt;
    }
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PaymentAnalyticsResponse {
        private long totalInvoices;
        private long paidInvoices;
        private long pendingInvoices;
        private long overdueInvoices;
        private BigDecimal totalAmountCollected;
        private BigDecimal totalAmountPending;
        private Map<String, Long> paymentsByMethod;
        private double collectionRate;
        private String generatedAt;
    }
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class GenerateReportRequest {
        private KpiReport.ReportScope scope;
        private LocalDate periodFrom;
        private LocalDate periodTo;
        private Long generatedBy;
    }
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class KpiReportResponse {
        private Long id;
        private String reportNumber;
        private String scope;
        private String metrics;
        private String periodFrom;
        private String periodTo;
        private Long generatedBy;
        private String generatedDate;
    }
}
