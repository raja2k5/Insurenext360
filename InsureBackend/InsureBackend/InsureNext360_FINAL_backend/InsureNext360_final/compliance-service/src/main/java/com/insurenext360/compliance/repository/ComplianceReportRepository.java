package com.insurenext360.compliance.repository;
import com.insurenext360.compliance.entity.ComplianceReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface ComplianceReportRepository extends JpaRepository<ComplianceReport, Long> {
    List<ComplianceReport> findByReportType(ComplianceReport.ReportType type);
    List<ComplianceReport> findByStatus(ComplianceReport.ReportStatus status);
    Optional<ComplianceReport> findByReportNumber(String reportNumber);
    List<ComplianceReport> findByGeneratedBy(Long userId);
}
