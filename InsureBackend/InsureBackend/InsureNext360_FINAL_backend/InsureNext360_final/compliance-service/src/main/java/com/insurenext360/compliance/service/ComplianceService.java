package com.insurenext360.compliance.service;
import com.insurenext360.compliance.dto.ComplianceDto.*;
import com.insurenext360.compliance.entity.ComplianceReport;
import com.insurenext360.compliance.repository.ComplianceReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
public class ComplianceService {
    private final ComplianceReportRepository reportRepository;
    @Transactional
    public ReportResponse generateReport(CreateReportRequest request) {
        ComplianceReport report = ComplianceReport.builder()
                .reportType(request.getReportType())
                .scope(request.getScope())
                .metrics(request.getMetrics())
                .periodFrom(request.getPeriodFrom())
                .periodTo(request.getPeriodTo())
                .generatedBy(request.getGeneratedBy())
                .status(ComplianceReport.ReportStatus.GENERATED)
                .build();
        return mapToResponse(reportRepository.save(report));
    }
    public ReportResponse getReportById(Long id) {
        return mapToResponse(reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found")));
    }
    public List<ReportResponse> getAllReports() {
        return reportRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }
    public List<ReportResponse> getReportsByType(ComplianceReport.ReportType type) {
        return reportRepository.findByReportType(type).stream()
                .map(this::mapToResponse).collect(Collectors.toList());
    }
    @Transactional
    public ReportResponse updateReportStatus(Long id, ComplianceReport.ReportStatus status) {
        ComplianceReport report = reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found"));
        report.setStatus(status);
        return mapToResponse(reportRepository.save(report));
    }
    private ReportResponse mapToResponse(ComplianceReport r) {
        return ReportResponse.builder()
                .id(r.getId()).reportNumber(r.getReportNumber())
                .reportType(r.getReportType().name()).scope(r.getScope()).metrics(r.getMetrics())
                .periodFrom(r.getPeriodFrom() != null ? r.getPeriodFrom().toString() : null)
                .periodTo(r.getPeriodTo() != null ? r.getPeriodTo().toString() : null)
                .generatedBy(r.getGeneratedBy()).status(r.getStatus().name())
                .generatedDate(r.getGeneratedDate() != null ? r.getGeneratedDate().toString() : null)
                .build();
    }
}
