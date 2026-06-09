package com.insurenext360.payment.service;
import com.insurenext360.payment.client.PolicyClient;
import com.insurenext360.payment.dto.PaymentDto.CreateInvoiceRequest;
import com.insurenext360.payment.dto.PaymentDto.InvoiceResponse;
import com.insurenext360.payment.dto.PaymentDto.MakePaymentRequest;
import com.insurenext360.payment.dto.PaymentDto.PaymentResponse;
import com.insurenext360.payment.entity.Invoice;
import com.insurenext360.payment.entity.Payment;
import com.insurenext360.payment.repository.InvoiceRepository;
import com.insurenext360.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final PolicyClient policyClient;
    @Transactional
    public InvoiceResponse createInvoice(CreateInvoiceRequest request) {
        Invoice invoice = Invoice.builder()
                .policyId(request.getPolicyId())
                .customerId(request.getCustomerId())
                .amount(request.getAmount())
                .dueDate(request.getDueDate())
                .description(request.getDescription())
                .build();
        return mapInvoice(invoiceRepository.save(invoice));
    }
    @Transactional(readOnly = true)
    public InvoiceResponse getInvoiceByNumber(String invoiceNumber) {
        return mapInvoice(invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new RuntimeException(
                        "Invoice not found: " + invoiceNumber)));
    }
    @Transactional(readOnly = true)
    public List<InvoiceResponse> getInvoicesByCustomer(Long customerId) {
        return invoiceRepository.findByCustomerId(customerId).stream()
                .map(this::mapInvoice)
                .collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<InvoiceResponse> getInvoicesByPolicy(String policyId) {
        return invoiceRepository.findByPolicyId(policyId).stream()
                .map(this::mapInvoice)
                .collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<InvoiceResponse> getAllInvoices() {
        return invoiceRepository.findAll().stream()
                .map(this::mapInvoice)
                .collect(Collectors.toList());
    }
    @Transactional
    public PaymentResponse makePayment(MakePaymentRequest request) {
        Invoice invoice = invoiceRepository
                .findByInvoiceNumber(request.getInvoiceNumber())
                .orElseThrow(() -> new RuntimeException(
                        "Invoice not found: " + request.getInvoiceNumber()));
        Payment payment = Payment.builder()
                .invoiceId(invoice.getId())
                .customerId(request.getCustomerId())
                .amount(request.getAmount())
                .paymentDate(request.getPaymentDate())
                .method(request.getMethod())
                .status(Payment.PaymentStatus.SUCCESS)
                .gatewayReference(request.getGatewayReference())
                .remarks(request.getRemarks())
                .build();
        Payment saved = paymentRepository.save(payment);
        invoice.setStatus(Invoice.InvoiceStatus.PAID);
        invoiceRepository.save(invoice);
        try {
            Map<String, Object> updateRequest = new HashMap<>();
            updateRequest.put("status", "ACTIVE");
            policyClient.activatePolicy(invoice.getPolicyId(), updateRequest);
            log.info("Policy {} activated after payment {}",
                    invoice.getPolicyId(), saved.getTransactionId());
        } catch (Exception e) {
            log.warn("Could not activate policy {} after payment: {}",
                    invoice.getPolicyId(), e.getMessage());
        }
        return mapPayment(saved, invoice.getInvoiceNumber());
    }
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByCustomer(Long customerId) {
        return paymentRepository.findByCustomerId(customerId).stream()
                .map(this::mapPaymentWithInvoice)
                .collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByInvoiceNumber(
            String invoiceNumber) {
        Invoice invoice = invoiceRepository
                .findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new RuntimeException(
                        "Invoice not found: " + invoiceNumber));
        return paymentRepository.findByInvoiceId(invoice.getId()).stream()
                .map(p -> mapPayment(p, invoiceNumber))
                .collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(this::mapPaymentWithInvoice)
                .collect(Collectors.toList());
    }
    @Transactional
    public PaymentResponse refundPaymentByTransactionId(
            String transactionId) {
        Payment payment = paymentRepository
                .findByTransactionId(transactionId)
                .orElseThrow(() -> new RuntimeException(
                        "Payment not found: " + transactionId));
        payment.setStatus(Payment.PaymentStatus.REFUNDED);
        return mapPaymentWithInvoice(paymentRepository.save(payment));
    }
    private PaymentResponse mapPaymentWithInvoice(Payment p) {
        String invoiceNumber = invoiceRepository.findById(p.getInvoiceId())
                .map(Invoice::getInvoiceNumber)
                .orElse("UNKNOWN");
        return mapPayment(p, invoiceNumber);
    }
    private InvoiceResponse mapInvoice(Invoice i) {
        return InvoiceResponse.builder()
                .id(i.getId())
                .invoiceNumber(i.getInvoiceNumber())
                .policyId(i.getPolicyId())
                .customerId(i.getCustomerId())
                .amount(i.getAmount())
                .dueDate(i.getDueDate() != null
                        ? i.getDueDate().toString() : null)
                .status(i.getStatus() != null
                        ? i.getStatus().name() : null)
                .description(i.getDescription())
                .createdAt(i.getCreatedAt() != null
                        ? i.getCreatedAt().toString() : null)
                .build();
    }
    private PaymentResponse mapPayment(Payment p, String invoiceNumber) {
        return PaymentResponse.builder()
                .id(p.getId())
                .transactionId(p.getTransactionId())
                .invoiceNumber(invoiceNumber)
                .customerId(p.getCustomerId())
                .amount(p.getAmount())
                .paymentDate(p.getPaymentDate() != null
                        ? p.getPaymentDate().toString() : null)
                .method(p.getMethod() != null
                        ? p.getMethod().name() : null)
                .status(p.getStatus() != null
                        ? p.getStatus().name() : null)
                .gatewayReference(p.getGatewayReference())
                .createdAt(p.getCreatedAt() != null
                        ? p.getCreatedAt().toString() : null)
                .build();
    }
}
