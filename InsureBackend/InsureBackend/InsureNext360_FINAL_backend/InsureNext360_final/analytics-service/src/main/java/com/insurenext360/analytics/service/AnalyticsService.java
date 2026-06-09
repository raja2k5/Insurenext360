package com.insurenext360.analytics.service;
import com.insurenext360.analytics.client.*;
import com.insurenext360.analytics.dto.AnalyticsDto.*;
import com.insurenext360.analytics.entity.KpiReport;
import com.insurenext360.analytics.repository.KpiReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {
    private final PolicyClient policyClient;
    private final ClaimsClient claimsClient;
    private final PaymentClient paymentClient;
    private final CustomerClient customerClient;
    private final KpiReportRepository kpiReportRepository;
    public KpiDashboardResponse getKpiDashboard(String token) {
        try {
            List<Map<String, Object>> policies = policyClient.getAllPolicies();
            List<Map<String, Object>> claims = claimsClient.getAllClaims();
            List<Map<String, Object>> payments = paymentClient.getAllPayments();
            List<Map<String, Object>> customers = customerClient.getAllCustomers();
            long totalPolicies = policies.size();
            long activePolicies = countByStatus(policies, "ACTIVE");
            long expiredPolicies = countByStatus(policies, "EXPIRED");
            long cancelledPolicies = countByStatus(policies, "CANCELLED");
            long totalCustomers = customers.size();
            long verifiedKyc = customers.stream()
                    .filter(c -> "VERIFIED".equals(c.get("kycStatus"))).count();
            long totalClaims = claims.size();
            long pendingClaims = claims.stream()
                    .filter(c -> "SUBMITTED".equals(c.get("status"))
                            || "UNDER_REVIEW".equals(c.get("status"))).count();
            long approvedClaims = countByStatus(claims, "APPROVED");
            long rejectedClaims = countByStatus(claims, "REJECTED");
            long settledClaims = countByStatus(claims, "SETTLED");
            BigDecimal totalPremium = payments.stream()
                    .filter(p -> "SUCCESS".equals(p.get("status")))
                    .map(p -> toBigDecimal(p.get("amount")))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            double claimRatio = totalPolicies > 0
                    ? Math.round((double) totalClaims / totalPolicies * 100 * 100.0) / 100.0 : 0;
            double settlementRate = totalClaims > 0
                    ? Math.round((double) settledClaims / totalClaims * 100 * 100.0) / 100.0 : 0;
            return KpiDashboardResponse.builder()
                    .totalPolicies(totalPolicies)
                    .activePolicies(activePolicies)
                    .expiredPolicies(expiredPolicies)
                    .cancelledPolicies(cancelledPolicies)
                    .totalCustomers(totalCustomers)
                    .verifiedKycCustomers(verifiedKyc)
                    .totalClaims(totalClaims)
                    .pendingClaims(pendingClaims)
                    .approvedClaims(approvedClaims)
                    .rejectedClaims(rejectedClaims)
                    .settledClaims(settledClaims)
                    .totalPremiumCollected(totalPremium)
                    .totalClaimsPaid(BigDecimal.ZERO)
                    .claimRatio(claimRatio)
                    .settlementRate(settlementRate)
                    .generatedAt(LocalDateTime.now().toString())
                    .build();
        } catch (Exception e) {
            log.error("Error generating KPI dashboard: {}", e.getMessage());
            throw new RuntimeException(
                    "Error generating KPI dashboard: " + e.getMessage());
        }
    }
    public PolicyAnalyticsResponse getPolicyAnalytics(String token) {
        List<Map<String, Object>> policies = policyClient.getAllPolicies();
        Map<String, Long> byType = policies.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getOrDefault("policyType", "UNKNOWN").toString(),
                        Collectors.counting()));
        BigDecimal totalCoverage = policies.stream()
                .map(p -> toBigDecimal(p.get("coverageAmount")))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPremium = policies.stream()
                .map(p -> toBigDecimal(p.get("premiumAmount")))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return PolicyAnalyticsResponse.builder()
                .totalPolicies(policies.size())
                .activePolicies(countByStatus(policies, "ACTIVE"))
                .expiredPolicies(countByStatus(policies, "EXPIRED"))
                .cancelledPolicies(countByStatus(policies, "CANCELLED"))
                .pendingPolicies(countByStatus(policies, "PENDING"))
                .policiesByType(byType)
                .totalCoverageAmount(totalCoverage)
                .totalPremiumAmount(totalPremium)
                .generatedAt(LocalDateTime.now().toString())
                .build();
    }
    public ClaimsAnalyticsResponse getClaimsAnalytics(String token) {
        List<Map<String, Object>> claims = claimsClient.getAllClaims();
        long total = claims.size();
        long approved = countByStatus(claims, "APPROVED");
        long rejected = countByStatus(claims, "REJECTED");
        Map<String, Long> byType = claims.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getOrDefault("claimType", "UNKNOWN").toString(),
                        Collectors.counting()));
        BigDecimal totalRequested = claims.stream()
                .map(c -> toBigDecimal(c.get("amountRequested")))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return ClaimsAnalyticsResponse.builder()
                .totalClaims(total)
                .submittedClaims(countByStatus(claims, "SUBMITTED"))
                .underReviewClaims(countByStatus(claims, "UNDER_REVIEW"))
                .approvedClaims(approved)
                .rejectedClaims(rejected)
                .settledClaims(countByStatus(claims, "SETTLED"))
                .closedClaims(countByStatus(claims, "CLOSED"))
                .claimsByType(byType)
                .totalAmountRequested(totalRequested)
                .totalAmountApproved(BigDecimal.ZERO)
                .approvalRate(total > 0
                        ? Math.round((double) approved / total * 100 * 100.0) / 100.0 : 0)
                .rejectionRate(total > 0
                        ? Math.round((double) rejected / total * 100 * 100.0) / 100.0 : 0)
                .generatedAt(LocalDateTime.now().toString())
                .build();
    }
    public PaymentAnalyticsResponse getPaymentAnalytics(String token) {
        List<Map<String, Object>> payments = paymentClient.getAllPayments();
        List<Map<String, Object>> invoices = paymentClient.getAllInvoices();
        long totalInvoices = invoices.size();
        long paidInvoices = countByStatus(invoices, "PAID");
        BigDecimal totalCollected = payments.stream()
                .filter(p -> "SUCCESS".equals(p.get("status")))
                .map(p -> toBigDecimal(p.get("amount")))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPending = invoices.stream()
                .filter(i -> "PENDING".equals(i.get("status")))
                .map(i -> toBigDecimal(i.get("amount")))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, Long> byMethod = payments.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getOrDefault("method", "UNKNOWN").toString(),
                        Collectors.counting()));
        return PaymentAnalyticsResponse.builder()
                .totalInvoices(totalInvoices)
                .paidInvoices(paidInvoices)
                .pendingInvoices(countByStatus(invoices, "PENDING"))
                .overdueInvoices(countByStatus(invoices, "OVERDUE"))
                .totalAmountCollected(totalCollected)
                .totalAmountPending(totalPending)
                .paymentsByMethod(byMethod)
                .collectionRate(totalInvoices > 0
                        ? Math.round((double) paidInvoices / totalInvoices * 100 * 100.0) / 100.0 : 0)
                .generatedAt(LocalDateTime.now().toString())
                .build();
    }
    @Transactional
    public KpiReportResponse generateKpiReport(
            GenerateReportRequest request, String token) {
        KpiDashboardResponse kpi = getKpiDashboard(token);
        String metrics = "Total Policies: " + kpi.getTotalPolicies()
                + " | Active: " + kpi.getActivePolicies()
                + " | Total Customers: " + kpi.getTotalCustomers()
                + " | KYC Verified: " + kpi.getVerifiedKycCustomers()
                + " | Total Claims: " + kpi.getTotalClaims()
                + " | Settled: " + kpi.getSettledClaims()
                + " | Claim Ratio: " + kpi.getClaimRatio() + "%"
                + " | Settlement Rate: " + kpi.getSettlementRate() + "%"
                + " | Premium Collected: Rs." + kpi.getTotalPremiumCollected();
        KpiReport report = KpiReport.builder()
                .scope(request.getScope())
                .metrics(metrics)
                .periodFrom(request.getPeriodFrom())
                .periodTo(request.getPeriodTo())
                .generatedBy(request.getGeneratedBy())
                .build();
        return mapReport(kpiReportRepository.save(report));
    }
    public List<KpiReportResponse> getAllReports() {
        return kpiReportRepository.findAll().stream()
                .map(this::mapReport).collect(Collectors.toList());
    }
    private long countByStatus(List<Map<String, Object>> list, String status) {
        return list.stream()
                .filter(m -> status.equals(m.get("status"))).count();
    }
    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return BigDecimal.ZERO;
        try {
            return new BigDecimal(value.toString());
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
    private KpiReportResponse mapReport(KpiReport r) {
        return KpiReportResponse.builder()
                .id(r.getId())
                .reportNumber(r.getReportNumber())
                .scope(r.getScope() != null ? r.getScope().name() : null)
                .metrics(r.getMetrics())
                .periodFrom(r.getPeriodFrom() != null
                        ? r.getPeriodFrom().toString() : null)
                .periodTo(r.getPeriodTo() != null
                        ? r.getPeriodTo().toString() : null)
                .generatedBy(r.getGeneratedBy())
                .generatedDate(r.getGeneratedDate() != null
                        ? r.getGeneratedDate().toString() : null)
                .build();
    }
}
