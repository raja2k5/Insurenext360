package com.insurenext360.policy.service;
import com.insurenext360.policy.client.CustomerClient;
import com.insurenext360.policy.client.NotificationClient;
import com.insurenext360.policy.client.PaymentClient;
import com.insurenext360.policy.dto.PolicyDto;
import com.insurenext360.policy.dto.PolicyDto.CreatePolicyRequest;
import com.insurenext360.policy.dto.PolicyDto.PolicyResponse;
import com.insurenext360.policy.dto.PolicyDto.PolicyTypeOption;
import com.insurenext360.policy.dto.PolicyDto.UnderwriterApprovalRequest;
import com.insurenext360.policy.dto.PolicyDto.UpdatePolicyRequest;
import com.insurenext360.policy.entity.Policy;
import com.insurenext360.policy.entity.Policy.PolicyStatus;
import com.insurenext360.policy.repository.PolicyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@Slf4j
public class PolicyService {
    private final PolicyRepository policyRepository;
    private final NotificationClient notificationClient;
    private final CustomerClient customerClient;
    private final PaymentClient paymentClient;
    @Transactional
    public PolicyResponse createPolicy(CreatePolicyRequest request) {
        Policy.PolicyType policyType = request.getPolicyType();
        LocalDate startDate = request.getStartDate();
        LocalDate endDate   = startDate.plusYears(1);
        try {
            var customer = customerClient.getCustomerById(request.getCustomerId());
            if (customer == null) {
                throw new RuntimeException(
                    "Customer profile not found. Please complete your profile first.");
            }
            String kycStatus = customer.getKycStatus();
            if (!"VERIFIED".equalsIgnoreCase(kycStatus)) {
                String reason = "PENDING".equalsIgnoreCase(kycStatus) || kycStatus == null
                    ? "KYC not submitted. Please upload your KYC documents and wait for verification."
                    : "UPLOADED".equalsIgnoreCase(kycStatus)
                    ? "KYC document uploaded but not yet verified. Please wait for agent verification."
                    : "REJECTED".equalsIgnoreCase(kycStatus)
                    ? "KYC was rejected. Please re-upload valid documents and get verified."
                    : "KYC verification required before purchasing a policy. Current status: " + kycStatus;
                throw new RuntimeException(reason);
            }
        } catch (RuntimeException e) {
            throw e; 
        } catch (Exception e) {
            log.warn("Could not verify KYC for customerId={}: {}", request.getCustomerId(), e.getMessage());
            throw new RuntimeException("Unable to verify KYC status. Please try again later.");
        }
        List<Policy.PolicyStatus> activeStatuses = List.of(
                Policy.PolicyStatus.DRAFT,
                Policy.PolicyStatus.PENDING_REVIEW,
                Policy.PolicyStatus.PENDING_PAYMENT,
                Policy.PolicyStatus.ACTIVE
        );
        boolean alreadyExists = policyRepository
                .existsByCustomerIdAndPolicyTypeAndStatusIn(
                        request.getCustomerId(), policyType, activeStatuses);
        if (alreadyExists) {
            throw new RuntimeException(
                "Customer already has an active " + policyType.getDisplayName()
                + ". Cancel the existing policy before buying a new one.");
        }
        boolean needsApproval = policyType.requiresUnderwriterApproval();
        String autoSignature = needsApproval
                ? null
                : "AUTO-" + System.currentTimeMillis();  
        Policy policy = Policy.builder()
                .customerId(request.getCustomerId())
                .agentId(request.getAgentId())
                .createdByUserId(request.getCreatedByUserId())
                .policyType(policyType)
                .coverageAmount(request.getCoverageAmount() != null
                        ? request.getCoverageAmount()
                        : policyType.getDefaultCoverage())
                .premiumAmount(policyType.getDefaultPremium())
                .premiumFrequency(
                        request.getPremiumFrequency() != null
                                ? request.getPremiumFrequency()
                                : Policy.PremiumFrequency.ANNUALLY)
                .startDate(startDate)
                .endDate(endDate)
                .description(request.getDescription() != null
                        ? request.getDescription()
                        : (policyType.getDisplayName() + " Policy").substring(0, Math.min(50, (policyType.getDisplayName() + " Policy").length())))
                .termsAndConditions(request.getTermsAndConditions())
                .status(needsApproval ? PolicyStatus.DRAFT : PolicyStatus.PENDING_PAYMENT)
                .underwriterApprovalSignature(autoSignature)
                .build();
        PolicyResponse saved = mapToResponse(policyRepository.save(policy));
        sendPolicyCreatedNotification(
                saved,
                request.getCustomerEmail(),
                request.getCustomerName());
        log.info("Policy {} created | type={} | status={} | needsApproval={}",
                saved.getPolicyNumber(), policyType, saved.getStatus(), needsApproval);
        return saved;
    }
    @Transactional
    public PolicyResponse approvePolicy(Long id, UnderwriterApprovalRequest request) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Policy not found: " + id));
        if (policy.getStatus() != PolicyStatus.DRAFT
                && policy.getStatus() != PolicyStatus.PENDING_REVIEW) {
            throw new RuntimeException(
                    "Policy cannot be approved. Current status: " + policy.getStatus()
                    + ". Only DRAFT or PENDING_REVIEW policies can be approved.");
        }
        if (policy.getCreatedByUserId() != null
                && policy.getCreatedByUserId().equals(request.getUnderwriterUserId())) {
            throw new RuntimeException(
                    "Four-Eyes Violation: Underwriter (userId="
                    + request.getUnderwriterUserId()
                    + ") cannot approve a policy they created.");
        }
        String approvalSignature = "UW-" + request.getUnderwriterUserId()
                + "-" + System.currentTimeMillis();
        policy.setUnderwriterApprovalSignature(approvalSignature);
        policy.setApprovedByUnderwriterId(request.getUnderwriterUserId());
        policy.setStatus(PolicyStatus.PENDING_PAYMENT);
        log.info("Policy {} approved by Underwriter userId={} → PENDING_PAYMENT (awaiting premium)",
                policy.getPolicyNumber(), request.getUnderwriterUserId());
        PolicyResponse saved = mapToResponse(policyRepository.save(policy));
        sendPolicyStatusNotification(saved,
                request.getCustomerEmail(), request.getCustomerName(),
                "Policy Approved — Payment Required — " + saved.getPolicyNumber(),
                "Your <strong>" + saved.getPolicyTypeDisplay() + "</strong> policy has been <strong style='color:green'>approved</strong> by our underwriter."
                + "<br><br><strong>Policy Number:</strong> " + saved.getPolicyNumber()
                + "<br><strong>Status:</strong> PENDING PAYMENT"
                + "<br><strong>Valid Until:</strong> " + saved.getEndDate()
                + "<br><br>Please log in and click <strong>Pay Now</strong> on your Policies page to complete your premium payment and activate the policy.",
                "POLICY_APPROVED");
        return saved;
    }
    @Transactional
    public PolicyResponse rejectPolicy(Long id, String rejectionReason, Long underwriterUserId) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Policy not found: " + id));
        if (policy.getStatus() != PolicyStatus.DRAFT
                && policy.getStatus() != PolicyStatus.PENDING_REVIEW) {
            throw new RuntimeException(
                    "Policy cannot be rejected. Current status: " + policy.getStatus()
                    + ". Only DRAFT or PENDING_REVIEW policies can be rejected.");
        }
        policy.setStatus(PolicyStatus.CANCELLED);
        policy.setRejectionReason(rejectionReason);
        log.info("Policy {} rejected by Underwriter userId={} | reason={}",
                policy.getPolicyNumber(), underwriterUserId, rejectionReason);
        PolicyResponse saved = mapToResponse(policyRepository.save(policy));
        sendPolicyStatusNotification(saved, null, null,
                "Policy Rejected — " + saved.getPolicyNumber(),
                "We regret to inform you that your <strong>" + saved.getPolicyTypeDisplay()
                + "</strong> policy application has been <strong style='color:red'>rejected</strong> by our underwriter."
                + "<br><br><strong>Policy Number:</strong> " + saved.getPolicyNumber()
                + "<br><strong>Reason:</strong> " + (rejectionReason != null ? rejectionReason : "Please contact your agent for details.")
                + "<br><br>Please contact your agent to discuss the next steps.",
                "POLICY_REJECTED");
        return saved;
    }
    @Transactional
    public PolicyResponse submitForReview(Long id) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Policy not found: " + id));
        if (policy.getStatus() != PolicyStatus.DRAFT) {
            throw new RuntimeException(
                    "Only DRAFT policies can be submitted for review. "
                    + "Current status: " + policy.getStatus());
        }
        policy.setStatus(PolicyStatus.PENDING_REVIEW);
        log.info("Policy {} submitted for Underwriter review", policy.getPolicyNumber());
        PolicyResponse saved = mapToResponse(policyRepository.save(policy));
        sendPolicyStatusNotification(saved, null, null,
                "Policy Under Review — " + saved.getPolicyNumber(),
                "Your <strong>" + saved.getPolicyTypeDisplay() + "</strong> policy application is now <strong>under review</strong> by our underwriting team."
                + "<br><br><strong>Policy Number:</strong> " + saved.getPolicyNumber()
                + "<br><strong>Status:</strong> PENDING REVIEW"
                + "<br><br>You will be notified once a decision has been made. This typically takes 1–3 business days.",
                "POLICY_REVIEW");
        return saved;
    }
    @Transactional
    public PolicyResponse updatePolicy(Long id, UpdatePolicyRequest request) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Policy not found"));
        if (request.getStatus() == PolicyStatus.ACTIVE) {
            throw new RuntimeException(
                    "Policy status cannot be set to ACTIVE through a general update. "
                    + "Use the Underwriter Approval endpoint: PUT /api/policies/{id}/approve");
        }
        if (request.getStatus() != null) policy.setStatus(request.getStatus());
        if (request.getDescription() != null) policy.setDescription(request.getDescription());
        return mapToResponse(policyRepository.save(policy));
    }
    @Transactional
    public PolicyResponse updatePolicyByNumber(String policyNumber, String status) {
        Policy policy = policyRepository.findByPolicyNumber(policyNumber)
                .orElseThrow(() -> new RuntimeException("Policy not found: " + policyNumber));
        if (status != null) {
            PolicyStatus newStatus = PolicyStatus.valueOf(status);
            if (newStatus == PolicyStatus.ACTIVE
                    && (policy.getUnderwriterApprovalSignature() == null
                        || policy.getUnderwriterApprovalSignature().isBlank())) {
                throw new RuntimeException(
                        "Cannot activate policy " + policyNumber
                        + " — Underwriter approval signature is missing.");
            }
            if (newStatus == PolicyStatus.ACTIVE
                    && policy.getStatus() != PolicyStatus.PENDING_PAYMENT
                    && policy.getStatus() != PolicyStatus.PENDING_REVIEW
                    && policy.getStatus() != PolicyStatus.DRAFT) {
                log.warn("Activating policy {} from unexpected status: {}",
                        policyNumber, policy.getStatus());
            }
            policy.setStatus(newStatus);
        }
        return mapToResponse(policyRepository.save(policy));
    }
    public PolicyResponse getPolicyById(Long id) {
        return mapToResponse(policyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Policy not found: " + id)));
    }
    public PolicyResponse getPolicyByNumber(String policyNumber) {
        return mapToResponse(policyRepository.findByPolicyNumber(policyNumber)
                .orElseThrow(() -> new RuntimeException("Policy not found: " + policyNumber)));
    }
    public List<PolicyResponse> getPoliciesByCustomer(Long customerId) {
        return policyRepository.findByCustomerId(customerId).stream()
                .map(this::mapToResponse).collect(Collectors.toList());
    }
    public List<PolicyResponse> getPoliciesByAgent(Long agentId) {
        return policyRepository.findByAgentId(agentId).stream()
                .map(this::mapToResponse).collect(Collectors.toList());
    }
    public List<PolicyResponse> getAllPolicies() {
        return policyRepository.findAll().stream()
                .map(this::mapToResponse).collect(Collectors.toList());
    }
    public List<PolicyResponse> getPoliciesByStatus(Policy.PolicyStatus status) {
        return policyRepository.findByStatus(status).stream()
                .map(this::mapToResponse).collect(Collectors.toList());
    }
    @Transactional
    public PolicyResponse renewPolicy(Long id, int additionalYears) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Policy not found"));
        policy.setEndDate(policy.getEndDate().plusYears(additionalYears));
        policy.setStatus(PolicyStatus.ACTIVE);
        log.info("Policy {} renewed for {} year(s) — new end date: {}",
                policy.getPolicyNumber(), additionalYears, policy.getEndDate());
        return mapToResponse(policyRepository.save(policy));
    }
    @Transactional
    public PolicyResponse extendPolicyEndDate(Long id, int years) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Policy not found"));
        policy.setEndDate(policy.getEndDate().plusYears(years));
        policy.setStatus(PolicyStatus.ACTIVE);
        return mapToResponse(policyRepository.save(policy));
    }
    @Transactional
    public PolicyResponse cancelPolicy(Long id) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Policy not found"));
        policy.setStatus(PolicyStatus.CANCELLED);
        return mapToResponse(policyRepository.save(policy));
    }
    public List<PolicyTypeOption> getPolicyTypeOptions() {
        return PolicyDto.getPolicyTypeOptions();
    }
    public void createInvoiceForPolicy(PolicyResponse policy) {
        try {
            double amount = policy.getPremiumAmount() != null
                    ? policy.getPremiumAmount().doubleValue() : 0.0;
            Map<String, Object> invoiceRequest = new HashMap<>();
            invoiceRequest.put("policyId", policy.getPolicyNumber());
            invoiceRequest.put("customerId", policy.getCustomerId());
            invoiceRequest.put("amount", amount);
            invoiceRequest.put("dueDate", policy.getStartDate());
            invoiceRequest.put("description",
                    "Premium payment for " + policy.getPolicyNumber()
                    + " — " + policy.getPolicyTypeDisplay());
            paymentClient.createInvoice(invoiceRequest);
            log.info("Invoice created for policy {}", policy.getPolicyNumber());
        } catch (Exception e) {
            log.error("Failed to create invoice for policy {}: {}",
                    policy.getPolicyNumber(), e.getMessage());
        }
    }
    @Async
    public void sendPolicyStatusNotification(PolicyResponse policy,
            String emailOverride, String nameOverride,
            String subject, String message, String category) {
        try {
            String email = emailOverride;
            String name  = nameOverride;
            if ((email == null || email.isBlank()) && policy.getCustomerId() != null) {
                try {
                    var customer = customerClient.getCustomerById(policy.getCustomerId());
                    if (customer != null) {
                        email = customer.getEmail();
                        name  = customer.getFullName();
                    }
                } catch (Exception ex) {
                    log.warn("Could not fetch customer email for notification: {}", ex.getMessage());
                }
            }
            if (email == null || email.isBlank()) return;
            Map<String, Object> notif = new HashMap<>();
            notif.put("userId",         policy.getCustomerId());
            notif.put("recipientEmail", email);
            notif.put("recipientName",  name != null ? name : "Valued Customer");
            notif.put("title",          subject);
            notif.put("subject",        subject);
            notif.put("message",        message);
            notif.put("category",       category);
            notif.put("relatedEntityId", policy.getPolicyNumber());
            notif.put("relatedPage",    "/policies");
            notif.put("channel",        "EMAIL");
            notificationClient.sendNotification(notif);
            if ("POLICY_APPROVED".equals(category) || "POLICY_REJECTED".equals(category)) {
                Map<String, Object> agentNotif = new HashMap<>(notif);
                agentNotif.put("receiverRole", "AGENT");
                agentNotif.put("title", ("POLICY_APPROVED".equals(category) ? "Policy Approved" : "Policy Rejected")
                    + " — " + policy.getPolicyNumber());
                notificationClient.sendNotification(agentNotif);
            }
        } catch (Exception e) {
            log.warn("Failed to send policy status notification [{}]: {}", category, e.getMessage());
        }
    }
    @Async
    public void sendPolicyCreatedNotification(PolicyResponse policy,
            String customerEmail, String customerName) {
        if (customerEmail == null || customerEmail.isBlank()) return;
        try {
            boolean isAutoApproved = policy.getStatus() != null
                    && "ACTIVE".equals(policy.getStatus());
            String statusNote = isAutoApproved
                    ? "Your policy is now <strong>ACTIVE</strong> and ready to use."
                    : "Your policy will become active once reviewed and approved by an Underwriter.";
            String message = (isAutoApproved
                    ? "Your insurance policy has been created and is now <strong>ACTIVE</strong>.<br><br>"
                    : "Your insurance policy has been created and is pending Underwriter review.<br><br>")
                    + "<strong>Policy Number:</strong> " + policy.getPolicyNumber() + "<br>"
                    + "<strong>Type:</strong> " + policy.getPolicyTypeDisplay() + "<br>"
                    + "<strong>Premium:</strong> Rs." + policy.getPremiumAmount() + "<br>"
                    + "<strong>Coverage:</strong> Rs." + policy.getCoverageAmount() + "<br>"
                    + "<strong>Start Date:</strong> " + policy.getStartDate() + "<br>"
                    + "<strong>End Date:</strong> " + policy.getEndDate() + "<br>"
                    + "<strong>Status:</strong> " + policy.getStatus() + "<br><br>"
                    + statusNote;
            Map<String, Object> notif = new HashMap<>();
            notif.put("userId", policy.getCustomerId());
            notif.put("recipientEmail", customerEmail);
            notif.put("recipientName", customerName != null ? customerName : "Valued Customer");
            notif.put("title", "Policy Created — " + policy.getPolicyTypeDisplay());
            notif.put("subject", "Policy Created — " + policy.getPolicyNumber());
            notif.put("message", message);
            notif.put("category", "POLICY_CREATED");
            notif.put("relatedEntityId", policy.getPolicyNumber());
            notif.put("relatedPage", "/policies");
            notif.put("channel", "EMAIL");
            notificationClient.sendNotification(notif);
            if ("DRAFT".equals(policy.getStatus())) {
                Map<String, Object> uwNotif = new HashMap<>();
                uwNotif.put("userId", policy.getCustomerId());
                uwNotif.put("title", "New Policy Awaiting Approval");
                uwNotif.put("subject", "New " + policy.getPolicyTypeDisplay() + " policy awaiting underwriter approval");
                uwNotif.put("message", "A new <strong>" + policy.getPolicyTypeDisplay()
                    + "</strong> policy requires your approval."
                    + "<br><strong>Policy Number:</strong> " + policy.getPolicyNumber()
                    + "<br><br>Please review in the Policies section.");
                uwNotif.put("category", "POLICY_PENDING_REVIEW");
                uwNotif.put("receiverRole", "UNDERWRITER");
                uwNotif.put("relatedEntityId", policy.getPolicyNumber());
                uwNotif.put("relatedPage", "/policies");
                uwNotif.put("channel", "EMAIL");
                notificationClient.sendNotification(uwNotif);
            }
        } catch (Exception e) {
            log.warn("Failed to send policy notification: {}", e.getMessage());
        }
    }
    private PolicyResponse mapToResponse(Policy p) {
        return PolicyResponse.builder()
                .id(p.getId())
                .policyNumber(p.getPolicyNumber())
                .customerId(p.getCustomerId())
                .agentId(p.getAgentId())
                .createdByUserId(p.getCreatedByUserId())
                .policyType(p.getPolicyType().name())
                .policyTypeDisplay(p.getPolicyType().getDisplayName())
                .coverageAmount(p.getCoverageAmount())
                .premiumAmount(p.getPremiumAmount())
                .premiumFrequency(p.getPremiumFrequency() != null
                        ? p.getPremiumFrequency().name() : null)
                .startDate(p.getStartDate() != null ? p.getStartDate().toString() : null)
                .endDate(p.getEndDate() != null ? p.getEndDate().toString() : null)
                .status(p.getStatus().name())
                .description(p.getDescription())
                .underwriterApprovalSignature(p.getUnderwriterApprovalSignature())
                .approvedByUnderwriterId(p.getApprovedByUnderwriterId())
                .rejectionReason(p.getRejectionReason())
                .createdAt(p.getCreatedAt() != null ? p.getCreatedAt().toString() : null)
                .build();
    }
}
