package com.insurenext360.claims.controller;
import com.insurenext360.claims.dto.ClaimDto.*;
import com.insurenext360.claims.entity.Claim;
import com.insurenext360.claims.entity.Settlement;
import com.insurenext360.claims.service.ClaimService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/claims")
@RequiredArgsConstructor
@Tag(
    name = "Claim Controller",
    description = "Claims Management APIs.\n\n"
            + "Claim Types: ACCIDENT, THEFT, FIRE, NATURAL_DISASTER, HEALTH, DEATH, "
            + "PROPERTY_DAMAGE, LIABILITY, TRAVEL, OTHER\n\n"
            + "Claim Status: SUBMITTED, UNDER_REVIEW, DOCUMENTS_REQUIRED, "
            + "APPROVED, REJECTED, SETTLED, CLOSED"
)
public class ClaimController {
    private final ClaimService claimService;
    @Operation(summary = "Submit a new claim")
    @PostMapping
    public ResponseEntity<ClaimResponse> submitClaim(
            @Valid @RequestBody SubmitClaimRequest request,
            Authentication authentication) {
        request.setSubmittedByUserId(extractUserId(authentication));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(claimService.submitClaim(request));
    }
    @Operation(summary = "Upload claim supporting document")
    @PostMapping(value = "/{id}/document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ClaimResponse> uploadDocument(
            @PathVariable Long id,
            @RequestPart("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(claimService.uploadClaimDocument(id, file));
    }
    @Operation(summary = "Download / view claim supporting document")
    @GetMapping("/{id}/document")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CLAIMS_ADJUSTER', 'POLICYHOLDER', 'UNDERWRITER', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) throws MalformedURLException {
        String docPath = claimService.getDocumentPath(id);
        if (docPath == null) return ResponseEntity.notFound().build();
        Path filePath = Paths.get(docPath);
        Resource resource = new UrlResource(filePath.toUri());
        if (!resource.exists() || !resource.isReadable()) return ResponseEntity.notFound().build();
        String filename = filePath.getFileName().toString();
        String contentType = filename.toLowerCase().endsWith(".pdf") ? "application/pdf"
                           : filename.toLowerCase().matches(".*\\.(jpg|jpeg)") ? "image/jpeg"
                           : filename.toLowerCase().endsWith(".png") ? "image/png"
                           : "application/octet-stream";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .header(HttpHeaders.CONTENT_TYPE, contentType)
                .body(resource);
    }
    @GetMapping("/{id}")
    public ResponseEntity<ClaimResponse> getClaimById(@PathVariable Long id) {
        return ResponseEntity.ok(claimService.getClaimById(id));
    }
    @GetMapping("/number/{claimNumber}")
    public ResponseEntity<ClaimResponse> getClaimByNumber(@PathVariable String claimNumber) {
        return ResponseEntity.ok(claimService.getClaimByNumber(claimNumber));
    }
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ClaimResponse>> getClaimsByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(claimService.getClaimsByCustomer(customerId));
    }
    @GetMapping("/policy/{policyId}")
    public ResponseEntity<List<ClaimResponse>> getClaimsByPolicy(@PathVariable Long policyId) {
        return ResponseEntity.ok(claimService.getClaimsByPolicy(policyId));
    }
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CLAIMS_ADJUSTER', 'UNDERWRITER', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<List<ClaimResponse>> getAllClaims() {
        return ResponseEntity.ok(claimService.getAllClaims());
    }
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLAIMS_ADJUSTER')")
    public ResponseEntity<List<ClaimResponse>> getClaimsByStatus(@PathVariable Claim.ClaimStatus status) {
        return ResponseEntity.ok(claimService.getClaimsByStatus(status));
    }
    @GetMapping("/adjuster/{adjusterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLAIMS_ADJUSTER')")
    public ResponseEntity<List<ClaimResponse>> getClaimsByAdjuster(@PathVariable Long adjusterId) {
        return ResponseEntity.ok(claimService.getClaimsByAdjuster(adjusterId));
    }
    @Operation(
        summary = "Update claim status or assign adjuster",
        description = "Four-Eyes enforced: the approver cannot be the same person who submitted the claim."
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CLAIMS_ADJUSTER')")
    public ResponseEntity<ClaimResponse> updateClaim(
            @PathVariable Long id,
            @RequestBody UpdateClaimRequest request,
            Authentication authentication) {
        request.setApproverUserId(extractUserId(authentication));
        return ResponseEntity.ok(claimService.updateClaim(id, request));
    }
    @Operation(summary = "Create settlement for an approved claim")
    @PostMapping("/settlements")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLAIMS_ADJUSTER')")
    public ResponseEntity<SettlementResponse> createSettlement(
            @Valid @RequestBody SettlementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(claimService.createSettlement(request));
    }
    @GetMapping("/settlements/claim/{claimId}")
    public ResponseEntity<SettlementResponse> getSettlementByClaimId(@PathVariable Long claimId) {
        SettlementResponse response = claimService.getSettlementByClaimId(claimId);
        if (response == null) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(response);
    }
    @PutMapping("/settlements/{settlementId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLAIMS_ADJUSTER')")
    public ResponseEntity<SettlementResponse> updateSettlementStatus(
            @PathVariable Long settlementId,
            @RequestParam Settlement.SettlementStatus status,
            @RequestParam(required = false) String paymentRef) {
        return ResponseEntity.ok(claimService.updateSettlementStatus(settlementId, status, paymentRef));
    }
    private Long extractUserId(Authentication authentication) {
        if (authentication == null) return null;
        try {
            if (authentication.getCredentials() instanceof Long)
                return (Long) authentication.getCredentials();
            if (authentication.getDetails() instanceof Map) {
                Object uid = ((Map<?, ?>) authentication.getDetails()).get("userId");
                if (uid != null) return Long.valueOf(uid.toString());
            }
        } catch (Exception ignored) {}
        return null;
    }
}
