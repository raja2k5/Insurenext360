package com.insurenext360.payment.dto;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.insurenext360.payment.entity.Payment;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
public class PaymentDto {
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateInvoiceRequest {
        @Schema(description = "Policy Number e.g. POL-1777443981890")
        @NotNull
        private String policyId;
        @NotNull
        private Long customerId;
        @NotNull
        @DecimalMin("1.00")
        private BigDecimal amount;
        @NotNull
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate dueDate;
        private String description;
    }
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MakePaymentRequest {
        @Schema(description = "Invoice Number e.g. INV-1777445286239")
        @NotNull
        private String invoiceNumber;
        @NotNull
        private Long customerId;
        @NotNull
        @DecimalMin("1.00")
        private BigDecimal amount;
        @NotNull
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate paymentDate;
        @Schema(
                description = "Payment method",
                allowableValues = {
                        "ONLINE_BANKING", "CREDIT_CARD", "DEBIT_CARD",
                        "UPI", "NEFT", "RTGS", "CHEQUE", "CASH"
                },
                example = "UPI"
        )
        @NotNull
        private Payment.PaymentMethod method;
        private String gatewayReference;
        private String remarks;
    }
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InvoiceResponse {
        private Long id;
        private String invoiceNumber;
        private String policyId;
        private Long customerId;
        private BigDecimal amount;
        private String dueDate;
        private String status;
        private String description;
        private String createdAt;
    }
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PaymentResponse {
        private Long id;
        private String transactionId;
        private String invoiceNumber;
        private Long customerId;
        private BigDecimal amount;
        private String paymentDate;
        private String method;
        private String status;
        private String gatewayReference;
        private String createdAt;
    }
}
