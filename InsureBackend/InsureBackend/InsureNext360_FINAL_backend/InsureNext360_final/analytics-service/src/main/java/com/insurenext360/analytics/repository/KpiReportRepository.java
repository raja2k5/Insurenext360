package com.insurenext360.analytics.repository;
import com.insurenext360.analytics.entity.KpiReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface KpiReportRepository extends JpaRepository<KpiReport, Long> {
    List<KpiReport> findByScope(KpiReport.ReportScope scope);
    List<KpiReport> findByGeneratedBy(Long userId);
}
