package com.insurenext360.policy.controller;
import com.insurenext360.policy.dto.PolicyDto.CreatePolicyRequest;
import com.insurenext360.policy.dto.PolicyDto.PolicyResponse;
import com.insurenext360.policy.dto.PolicyDto.PolicyTypeOption;
import com.insurenext360.policy.dto.PolicyDto.UnderwriterApprovalRequest;
import com.insurenext360.policy.dto.PolicyDto.UpdatePolicyRequest;
import com.insurenext360.policy.entity.Policy;
import com.insurenext360.policy.service.PolicyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/policies")
@RequiredArgsConstructor
@Tag(name = "Policy Controller", description = "Policy Management APIs")
public class PolicyController {
    private final PolicyService policyService;
    @Operation(
        summary = "Create a new policy",
        description = "Creates a policy in DRAFT status. "
                + "Only ADMIN or AGENT can create policies. "
                + "UNDERWRITER cannot create retail policies directly. "
                + "Policy will remain in DRAFT until submitted for review "
                + "and approved by an Underwriter."
    )
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'POLICYHOLDER')")
    public ResponseEntity<PolicyResponse> createPolicy(
            @Valid @RequestBody CreatePolicyRequest request,
            Authentication authentication) {
        Long callerUserId = extractUserId(authentication);
        request.setCreatedByUserId(callerUserId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(policyService.createPolicy(request));
    }
    @Operation(
        summary = "Submit policy for Underwriter review",
        description = "Moves policy from DRAFT to PENDING_REVIEW status. "
                + "This places it in the Underwriter's approval queue."
    )
    @PutMapping("/{id}/submit-for-review")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<PolicyResponse> submitForReview(
            @PathVariable Long id) {
        return ResponseEntity.ok(policyService.submitForReview(id));
    }
    @Operation(
        summary = "Underwriter approves policy",
        description = "ONLY accessible by UNDERWRITER role. "
                + "This is the sole endpoint that can move a policy to ACTIVE status. "
                + "Requires the Underwriter's risk assessment notes. "
                + "Hard block: Underwriter cannot approve a policy they created themselves."
    )
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('UNDERWRITER')")
    public ResponseEntity<PolicyResponse> approvePolicy(
            @PathVariable Long id,
            @Valid @RequestBody UnderwriterApprovalRequest request,
            Authentication authentication) {
        Long callerUserId = extractUserId(authentication);
        request.setUnderwriterUserId(callerUserId);
        return ResponseEntity.ok(policyService.approvePolicy(id, request));
    }
    @Operation(summary = "Underwriter rejects a DRAFT or PENDING_REVIEW policy")
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('UNDERWRITER')")
    public ResponseEntity<PolicyResponse> rejectPolicy(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, String> body,
            Authentication authentication) {
        Long underwriterUserId = extractUserId(authentication);
        String reason = body != null ? body.getOrDefault("rejectionReason", "Rejected by underwriter") : "Rejected by underwriter";
        return ResponseEntity.ok(policyService.rejectPolicy(id, reason, underwriterUserId));
    }
    @GetMapping("/types")
    public ResponseEntity<List<PolicyTypeOption>> getPolicyTypes() {
        return ResponseEntity.ok(policyService.getPolicyTypeOptions());
    }
    @GetMapping("/{id}")
    public ResponseEntity<PolicyResponse> getPolicyById(@PathVariable Long id) {
        return ResponseEntity.ok(policyService.getPolicyById(id));
    }
    @GetMapping("/number/{policyNumber}")
    public ResponseEntity<PolicyResponse> getPolicyByNumber(
            @PathVariable String policyNumber) {
        return ResponseEntity.ok(policyService.getPolicyByNumber(policyNumber));
    }
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<PolicyResponse>> getPoliciesByCustomer(
            @PathVariable Long customerId) {
        return ResponseEntity.ok(policyService.getPoliciesByCustomer(customerId));
    }
    @GetMapping("/agent/{agentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<List<PolicyResponse>> getPoliciesByAgent(
            @PathVariable Long agentId) {
        return ResponseEntity.ok(policyService.getPoliciesByAgent(agentId));
    }
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'UNDERWRITER', 'COMPLIANCE_OFFICER', 'CLAIMS_ADJUSTER')")
    public ResponseEntity<List<PolicyResponse>> getAllPolicies() {
        return ResponseEntity.ok(policyService.getAllPolicies());
    }
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'UNDERWRITER', 'CLAIMS_ADJUSTER')")
    public ResponseEntity<List<PolicyResponse>> getPoliciesByStatus(
            @PathVariable Policy.PolicyStatus status) {
        return ResponseEntity.ok(policyService.getPoliciesByStatus(status));
    }
    @Operation(
        summary = "Update policy details or status",
        description = "Cannot be used to set status = ACTIVE. "
                + "Use PUT /api/policies/{id}/approve for that."
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<PolicyResponse> updatePolicy(
            @PathVariable Long id,
            @RequestBody UpdatePolicyRequest request) {
        return ResponseEntity.ok(policyService.updatePolicy(id, request));
    }
    @Operation(summary = "Update policy status by number — internal Feign call from payment-service")
    @PutMapping("/number/{policyNumber}/status")
    public ResponseEntity<PolicyResponse> updatePolicyStatusByNumber(
            @PathVariable String policyNumber,
            @RequestBody Map<String, Object> request) {
        String status = (String) request.get("status");
        return ResponseEntity.ok(policyService.updatePolicyByNumber(policyNumber, status));
    }
    @PutMapping("/{id}/renew")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'POLICYHOLDER')")
    public ResponseEntity<PolicyResponse> renewPolicy(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int years) {
        return ResponseEntity.ok(policyService.renewPolicy(id, years));
    }
    @PutMapping("/{id}/extend")
    public ResponseEntity<PolicyResponse> extendPolicy(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int years) {
        return ResponseEntity.ok(policyService.extendPolicyEndDate(id, years));
    }
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<PolicyResponse> cancelPolicy(@PathVariable Long id) {
        return ResponseEntity.ok(policyService.cancelPolicy(id));
    }
    private Long extractUserId(Authentication authentication) {
        if (authentication == null) return null;
        try {
            if (authentication.getCredentials() instanceof Long) {
                return (Long) authentication.getCredentials();
            }
            if (authentication.getDetails() instanceof Map) {
                Object uid = ((Map<?, ?>) authentication.getDetails()).get("userId");
                if (uid != null) return Long.valueOf(uid.toString());
            }
        } catch (Exception e) {
        }
        return null;
    }
}
