package com.insurenext360.claims.dto;
import com.insurenext360.claims.entity.Claim;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public class ClaimDto {
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SubmitClaimRequest {
        @NotNull private Long policyId;
        @NotNull private Long customerId;
        @NotNull private Claim.ClaimType claimType;
        @NotNull private LocalDate claimDate;
        private String incidentDescription;
        @NotNull private BigDecimal amountRequested;
        private String customerEmail;
        private String customerName;
        private Long submittedByUserId;
    }
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class UpdateClaimRequest {
        private Claim.ClaimStatus status;
        private Long assignedAdjusterId;
        private String rejectionReason;
        private Long approverUserId;
        private String customerEmail;
        private String customerName;
    }
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SettlementRequest {
        @NotNull private Long claimId;
        @NotNull private BigDecimal amountApproved;
        private String approvedBy;
        @NotNull private LocalDate settlementDate;
        private String remarks;
        private String customerEmail;
        private String customerName;
    }
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ClaimResponse {
        private Long id;
        private String claimNumber;
        private Long policyId;
        private Long customerId;
        private Long assignedAdjusterId;
        private Long submittedByUserId;
        private String claimType;
        private String claimDate;
        private String incidentDescription;
        private BigDecimal amountRequested;
        private String status;
        private String rejectionReason;
        private boolean hasDocument;
        private String createdAt;
    }
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SettlementResponse {
        private Long id;
        private Long claimId;
        private BigDecimal amountApproved;
        private String approvedBy;
        private String settlementDate;
        private String status;
        private String paymentReference;
        private String remarks;
    }
}
