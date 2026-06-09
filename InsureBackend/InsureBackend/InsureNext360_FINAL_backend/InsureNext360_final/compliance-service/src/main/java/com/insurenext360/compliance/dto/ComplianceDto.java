package com.insurenext360.compliance.dto;
import com.insurenext360.compliance.entity.ComplianceReport;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
public class ComplianceDto {
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CreateReportRequest {
        @NotNull private ComplianceReport.ReportType reportType;
        private String scope;
        private String metrics;
        @NotNull private LocalDate periodFrom;
        @NotNull private LocalDate periodTo;
        @NotNull private Long generatedBy;
    }
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReportResponse {
        private Long id;
        private String reportNumber;
        private String reportType;
        private String scope;
        private String metrics;
        private String periodFrom;
        private String periodTo;
        private Long generatedBy;
        private String status;
        private String generatedDate;
    }
}
