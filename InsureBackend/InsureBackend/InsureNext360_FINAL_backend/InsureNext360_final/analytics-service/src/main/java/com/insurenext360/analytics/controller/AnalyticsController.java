package com.insurenext360.analytics.controller;
import com.insurenext360.analytics.dto.AnalyticsDto.*;
import com.insurenext360.analytics.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(
    name = "Analytics Controller",
    description = "Real-time Analytics and KPI Dashboard.\n\n"
            + "Fetches live data from all microservices:\n"
            + "- Policy Service (8083)\n"
            + "- Claims Service (8084)\n"
            + "- Payment Service (8085)\n"
            + "- Customer Service (8082)"
)
public class AnalyticsController {
    private final AnalyticsService analyticsService;
    @Operation(
        summary = "Get KPI Dashboard",
        description = "Returns complete KPI with:\n"
                + "- Policy stats (total, active, expired, cancelled)\n"
                + "- Customer stats (total, KYC verified)\n"
                + "- Claims stats (total, pending, approved, rejected, settled)\n"
                + "- Premium collected\n"
                + "- Claim Ratio % and Settlement Rate %"
    )
    @GetMapping("/kpi")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<KpiDashboardResponse> getKpiDashboard(
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(analyticsService.getKpiDashboard(token));
    }
    @Operation(
        summary = "Get Policy Analytics",
        description = "Returns policy breakdown by status and type with amounts"
    )
    @GetMapping("/policies")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE_OFFICER', 'UNDERWRITER')")
    public ResponseEntity<PolicyAnalyticsResponse> getPolicyAnalytics(
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(analyticsService.getPolicyAnalytics(token));
    }
    @Operation(
        summary = "Get Claims Analytics",
        description = "Returns claims breakdown by status and type with approval/rejection rates"
    )
    @GetMapping("/claims")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE_OFFICER', 'CLAIMS_ADJUSTER')")
    public ResponseEntity<ClaimsAnalyticsResponse> getClaimsAnalytics(
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(analyticsService.getClaimsAnalytics(token));
    }
    @Operation(
        summary = "Get Payment Analytics",
        description = "Returns payment breakdown by method with collection rate"
    )
    @GetMapping("/payments")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<PaymentAnalyticsResponse> getPaymentAnalytics(
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(analyticsService.getPaymentAnalytics(token));
    }
    @Operation(
        summary = "Generate and Save KPI Report",
        description = "Generates KPI report and saves to database.\n"
                + "Scope options: DAILY, WEEKLY, MONTHLY, QUARTERLY, ANNUAL, CUSTOM"
    )
    @PostMapping("/reports/generate")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<KpiReportResponse> generateKpiReport(
            @RequestBody GenerateReportRequest request,
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(analyticsService.generateKpiReport(request, token));
    }
    @Operation(summary = "Get all saved KPI reports")
    @GetMapping("/reports")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<List<KpiReportResponse>> getAllReports() {
        return ResponseEntity.ok(analyticsService.getAllReports());
    }
}
