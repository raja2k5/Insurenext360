package com.insurenext360.customer.controller;
import com.insurenext360.customer.dto.CustomerDto.*;
import com.insurenext360.customer.entity.Customer;
import com.insurenext360.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Customer Controller")
public class CustomerController {
    private final CustomerService customerService;
    @Operation(summary = "Create customer profile")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'POLICYHOLDER')")
    public ResponseEntity<CustomerResponse> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerService.createCustomerProfile(request));
    }
    @Operation(summary = "Get customer by ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'UNDERWRITER', 'CLAIMS_ADJUSTER', 'POLICYHOLDER')")
    public ResponseEntity<CustomerResponse> getCustomerById(
            @PathVariable Long id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }
    @Operation(summary = "Get customer by User ID")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'UNDERWRITER', 'COMPLIANCE_OFFICER', 'POLICYHOLDER')")
    public ResponseEntity<CustomerResponse> getCustomerByUserId(
            @PathVariable Long userId) {
        return ResponseEntity.ok(customerService.getCustomerByUserId(userId));
    }
    @Operation(summary = "Get my own customer profile (POLICYHOLDER only — uses JWT userId)")
    @GetMapping("/me")
    @PreAuthorize("hasRole('POLICYHOLDER')")
    public ResponseEntity<CustomerResponse> getMyProfile(
            Authentication authentication,
            jakarta.servlet.http.HttpServletRequest request) {
        Long userId = null;
        if (authentication != null && authentication.getCredentials() instanceof Long) {
            userId = (Long) authentication.getCredentials();
        }
        if (userId == null) {
            String headerUserId = request.getHeader("X-User-Id");
            if (headerUserId != null && !headerUserId.isBlank()) {
                try { userId = Long.parseLong(headerUserId); }
                catch (NumberFormatException ignored) {}
            }
        }
        if (userId == null) {
            log.warn("POLICYHOLDER /me — cannot determine userId from JWT or header");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        log.info("POLICYHOLDER /me — userId={}", userId);
        try {
            return ResponseEntity.ok(customerService.getCustomerByUserId(userId));
        } catch (Exception e) {
            log.warn("POLICYHOLDER /me — no customer found for userId={}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    @Operation(summary = "Get all customers")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'UNDERWRITER', 'CLAIMS_ADJUSTER', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }
    @Operation(summary = "Get customers by KYC status")
    @GetMapping("/kyc-status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'UNDERWRITER')")
    public ResponseEntity<List<CustomerResponse>> getCustomersByKycStatus(
            @PathVariable Customer.KycStatus status) {
        return ResponseEntity.ok(customerService.getCustomersByKycStatus(status));
    }
    @Operation(summary = "Update customer profile")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'POLICYHOLDER')")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable Long id,
            @RequestBody UpdateCustomerRequest request) {
        return ResponseEntity.ok(customerService.updateCustomer(id, request));
    }
    @Operation(
        summary = "Upload KYC document",
        description = "Agent or Policyholder only. Admin is NOT allowed to upload KYC documents."
    )
    @PostMapping(value = "/{id}/kyc/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('AGENT', 'POLICYHOLDER')")
    public ResponseEntity<CustomerResponse> uploadKycDocument(
            @PathVariable Long id,
            @RequestParam("documentType") String documentType,
            @RequestParam("documentNumber") String documentNumber,
            @RequestPart("file") MultipartFile file) throws IOException {
        KycRequest kycRequest = new KycRequest(documentType, documentNumber);
        return ResponseEntity.ok(customerService.uploadKycDocument(id, kycRequest, file));
    }
    @Operation(summary = "View KYC document")
    @GetMapping("/{id}/kyc/view")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'UNDERWRITER', 'COMPLIANCE_OFFICER', 'POLICYHOLDER')")
    public ResponseEntity<Resource> viewKycDocument(@PathVariable Long id) {
        try {
            String storedPath = customerService.getKycDocumentPath(id);
            Path path = Paths.get(storedPath).toAbsolutePath().normalize();
            if (!Files.exists(path)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            byte[] bytes = Files.readAllBytes(path);
            String fname = path.getFileName().toString().toLowerCase();
            String ct = fname.endsWith(".pdf")  ? "application/pdf"
                      : fname.endsWith(".png")  ? "image/png"
                      : "image/jpeg";
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(ct))
                    .contentLength(bytes.length)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + path.getFileName() + "\"")
                    .body(new ByteArrayResource(bytes));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    @Operation(summary = "Update KYC status (verify or reject)")
    @PutMapping("/{id}/kyc/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'UNDERWRITER')")
    public ResponseEntity<CustomerResponse> updateKycStatus(
            @PathVariable Long id,
            @RequestParam Customer.KycStatus status) {
        return ResponseEntity.ok(customerService.updateKycStatus(id, status));
    }
}
