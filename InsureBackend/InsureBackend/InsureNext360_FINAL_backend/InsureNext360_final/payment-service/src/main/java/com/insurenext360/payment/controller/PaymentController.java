package com.insurenext360.payment.controller;
import com.insurenext360.payment.dto.PaymentDto.CreateInvoiceRequest;
import com.insurenext360.payment.dto.PaymentDto.InvoiceResponse;
import com.insurenext360.payment.dto.PaymentDto.MakePaymentRequest;
import com.insurenext360.payment.dto.PaymentDto.PaymentResponse;
import com.insurenext360.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payment Controller", description = "Invoice and Payment Management")
public class PaymentController {
    private final PaymentService paymentService;
    @Operation(summary = "Create invoice for a policy")
    @PostMapping("/invoices")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'POLICYHOLDER', 'UNDERWRITER', 'CLAIMS_ADJUSTER')")
    public ResponseEntity<InvoiceResponse> createInvoice(
            @Valid @RequestBody CreateInvoiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.createInvoice(request));
    }
    @Operation(summary = "Get invoice by invoice number")
    @GetMapping("/invoices/number/{invoiceNumber}")
    public ResponseEntity<InvoiceResponse> getInvoiceByNumber(
            @PathVariable String invoiceNumber) {
        return ResponseEntity.ok(
                paymentService.getInvoiceByNumber(invoiceNumber));
    }
    @Operation(summary = "Get all invoices by customer ID")
    @GetMapping("/invoices/customer/{customerId}")
    public ResponseEntity<List<InvoiceResponse>> getInvoicesByCustomer(
            @PathVariable Long customerId) {
        return ResponseEntity.ok(
                paymentService.getInvoicesByCustomer(customerId));
    }
    @Operation(summary = "Get all invoices by policy number")
    @GetMapping("/invoices/policy/{policyId}")
    public ResponseEntity<List<InvoiceResponse>> getInvoicesByPolicy(
            @PathVariable String policyId) {
        return ResponseEntity.ok(
                paymentService.getInvoicesByPolicy(policyId));
    }
    @Operation(summary = "Get all invoices")
    @GetMapping("/invoices")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'COMPLIANCE_OFFICER', 'CLAIMS_ADJUSTER')")
    public ResponseEntity<List<InvoiceResponse>> getAllInvoices() {
        return ResponseEntity.ok(paymentService.getAllInvoices());
    }
    @Operation(summary = "Make payment for an invoice")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'POLICYHOLDER')")
    public ResponseEntity<PaymentResponse> makePayment(
            @Valid @RequestBody MakePaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.makePayment(request));
    }
    @Operation(summary = "Get all payments by customer ID")
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByCustomer(
            @PathVariable Long customerId) {
        return ResponseEntity.ok(
                paymentService.getPaymentsByCustomer(customerId));
    }
    @Operation(summary = "Get all payments by invoice number")
    @GetMapping("/invoice/number/{invoiceNumber}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByInvoiceNumber(
            @PathVariable String invoiceNumber) {
        return ResponseEntity.ok(
                paymentService.getPaymentsByInvoiceNumber(invoiceNumber));
    }
    @Operation(summary = "Get all payments")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE_OFFICER', 'AGENT', 'CLAIMS_ADJUSTER', 'UNDERWRITER')")
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }
    @Operation(summary = "Refund a payment by transaction ID")
    @PutMapping("/refund/{transactionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentResponse> refundPayment(
            @PathVariable String transactionId) {
        return ResponseEntity.ok(
                paymentService.refundPaymentByTransactionId(transactionId));
    }
}
