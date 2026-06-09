package com.insurenext360.compliance.controller;
import com.insurenext360.compliance.dto.ComplianceDto.*;
import com.insurenext360.compliance.entity.ComplianceReport;
import com.insurenext360.compliance.service.ComplianceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/compliance")
@RequiredArgsConstructor
@Tag(
    name = "Compliance Controller",
    description = "Compliance Reports API.\n\n"
            + "COMPLIANCE_OFFICER: Can generate and submit reports.\n"
            + "ADMIN: Full access — generate, submit, approve, archive."
)
public class ComplianceController {
    private final ComplianceService complianceService;
    @Operation(
        summary = "Generate a compliance report",
        description = "ADMIN and COMPLIANCE_OFFICER can generate reports."
    )
    @PostMapping("/reports")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<ReportResponse> generateReport(
            @Valid @RequestBody CreateReportRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(complianceService.generateReport(request));
    }
    @Operation(
        summary = "Update report status",
        description = "ADMIN can approve/archive. COMPLIANCE_OFFICER can submit generated reports."
    )
    @PutMapping("/reports/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<ReportResponse> updateReportStatus(
            @PathVariable Long id,
            @RequestParam ComplianceReport.ReportStatus status) {
        return ResponseEntity.ok(complianceService.updateReportStatus(id, status));
    }
    @Operation(summary = "Get report by ID — ADMIN and COMPLIANCE_OFFICER")
    @GetMapping("/reports/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<ReportResponse> getReportById(@PathVariable Long id) {
        return ResponseEntity.ok(complianceService.getReportById(id));
    }
    @Operation(summary = "Get all compliance reports — ADMIN and COMPLIANCE_OFFICER")
    @GetMapping("/reports")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<List<ReportResponse>> getAllReports() {
        return ResponseEntity.ok(complianceService.getAllReports());
    }
    @Operation(summary = "Get reports by type — ADMIN and COMPLIANCE_OFFICER")
    @GetMapping("/reports/type/{type}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<List<ReportResponse>> getReportsByType(
            @PathVariable ComplianceReport.ReportType type) {
        return ResponseEntity.ok(complianceService.getReportsByType(type));
    }
}
