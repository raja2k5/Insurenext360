package com.insurenext360.claims.service;
import com.insurenext360.claims.client.NotificationClient;
import com.insurenext360.claims.dto.ClaimDto.*;
import com.insurenext360.claims.entity.Claim;
import com.insurenext360.claims.entity.Settlement;
import com.insurenext360.claims.repository.ClaimRepository;
import com.insurenext360.claims.repository.SettlementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@Slf4j
public class ClaimService {
    private final ClaimRepository claimRepository;
    private final SettlementRepository settlementRepository;
    private final NotificationClient notificationClient;
    @Value("${file.upload.claims-dir:./uploads/claims}")
    private String claimsUploadDir;
    @Transactional
    public ClaimResponse submitClaim(SubmitClaimRequest request) {
        Claim claim = Claim.builder()
                .policyId(request.getPolicyId())
                .customerId(request.getCustomerId())
                .submittedByUserId(request.getSubmittedByUserId())
                .claimType(request.getClaimType())
                .claimDate(request.getClaimDate())
                .incidentDescription(request.getIncidentDescription())
                .amountRequested(request.getAmountRequested())
                .status(Claim.ClaimStatus.SUBMITTED)
                .build();
        ClaimResponse saved = mapToResponse(claimRepository.save(claim));
        sendClaimNotification(saved, request.getCustomerEmail(),
                request.getCustomerName(), "SUBMITTED");
        return saved;
    }
    @Transactional
    public ClaimResponse uploadClaimDocument(Long claimId, MultipartFile file)
            throws IOException {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));
        Path uploadPath = Paths.get(claimsUploadDir);
        if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);
        String filename = "claim_" + claimId + "_" + System.currentTimeMillis()
                + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        claim.setDocumentPath(filePath.toString());
        return mapToResponse(claimRepository.save(claim));
    }
    public String getDocumentPath(Long claimId) {
        return claimRepository.findById(claimId)
                .map(Claim::getDocumentPath)
                .orElse(null);
    }
    @Transactional
    public ClaimResponse updateClaim(Long id, UpdateClaimRequest request) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Claim not found"));
        if (request.getStatus() == Claim.ClaimStatus.APPROVED
                || request.getStatus() == Claim.ClaimStatus.REJECTED) {
            if (request.getApproverUserId() != null
                    && claim.getSubmittedByUserId() != null
                    && claim.getSubmittedByUserId().equals(request.getApproverUserId())) {
                throw new RuntimeException(
                        "Four-Eyes Violation: The approver (userId="
                        + request.getApproverUserId()
                        + ") cannot approve or reject a claim they submitted. "
                        + "Claim: " + claim.getClaimNumber());
            }
        }
        Claim.ClaimStatus oldStatus = claim.getStatus();
        if (request.getStatus() != null) claim.setStatus(request.getStatus());
        if (request.getAssignedAdjusterId() != null)
            claim.setAssignedAdjusterId(request.getAssignedAdjusterId());
        if (request.getRejectionReason() != null)
            claim.setRejectionReason(request.getRejectionReason());
        ClaimResponse updated = mapToResponse(claimRepository.save(claim));
        if (request.getStatus() != null && request.getStatus() != oldStatus) {
            if (request.getStatus() == Claim.ClaimStatus.APPROVED
                    || request.getStatus() == Claim.ClaimStatus.REJECTED) {
                sendClaimStatusNotification(updated,
                        request.getCustomerEmail(),
                        request.getCustomerName(),
                        request.getStatus().name(),
                        request.getRejectionReason());
            }
        }
        return updated;
    }
    @Transactional
    public void softDeleteClaim(Long id, String deletedByUsername) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Claim not found: " + id));
        claim.setDeletedAt(LocalDateTime.now());
        claim.setDeletedBy(deletedByUsername);
        claimRepository.save(claim);
        log.info("Claim {} soft-deleted by {}", claim.getClaimNumber(), deletedByUsername);
    }
    @Transactional(readOnly = true)
    public ClaimResponse getClaimById(Long id) {
        return mapToResponse(claimRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Claim not found")));
    }
    @Transactional(readOnly = true)
    public ClaimResponse getClaimByNumber(String claimNumber) {
        return mapToResponse(claimRepository.findByClaimNumber(claimNumber)
                .orElseThrow(() -> new RuntimeException("Claim not found")));
    }
    @Transactional(readOnly = true)
    public List<ClaimResponse> getClaimsByCustomer(Long customerId) {
        return claimRepository.findByCustomerId(customerId).stream()
                .filter(c -> c.getDeletedAt() == null)
                .map(this::mapToResponse).collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<ClaimResponse> getClaimsByPolicy(Long policyId) {
        return claimRepository.findByPolicyId(policyId).stream()
                .filter(c -> c.getDeletedAt() == null)
                .map(this::mapToResponse).collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<ClaimResponse> getAllClaims() {
        return claimRepository.findAll().stream()
                .filter(c -> c.getDeletedAt() == null)
                .map(this::mapToResponse).collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<ClaimResponse> getClaimsByStatus(Claim.ClaimStatus status) {
        return claimRepository.findByStatus(status).stream()
                .filter(c -> c.getDeletedAt() == null)
                .map(this::mapToResponse).collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<ClaimResponse> getClaimsByAdjuster(Long adjusterId) {
        return claimRepository.findByAssignedAdjusterId(adjusterId).stream()
                .filter(c -> c.getDeletedAt() == null)
                .map(this::mapToResponse).collect(Collectors.toList());
    }
    @Transactional
    public SettlementResponse createSettlement(SettlementRequest request) {
        Claim claim = claimRepository.findById(request.getClaimId())
                .orElseThrow(() -> new RuntimeException("Claim not found"));
        claim.setStatus(Claim.ClaimStatus.SETTLED);
        claimRepository.save(claim);
        Settlement settlement = Settlement.builder()
                .claimId(request.getClaimId())
                .amountApproved(request.getAmountApproved())
                .approvedBy(request.getApprovedBy())
                .settlementDate(request.getSettlementDate())
                .remarks(request.getRemarks())
                .status(Settlement.SettlementStatus.PENDING)
                .build();
        SettlementResponse saved = mapSettlement(settlementRepository.save(settlement));
        sendSettlementNotification(saved, request.getCustomerEmail(),
                request.getCustomerName(), request.getClaimId());
        return saved;
    }
    @Transactional(readOnly = true)
    public SettlementResponse getSettlementByClaimId(Long claimId) {
        return settlementRepository.findByClaimId(claimId)
                .map(this::mapSettlement)
                .orElse(null);
    }
    @Transactional
    public SettlementResponse updateSettlementStatus(Long settlementId,
            Settlement.SettlementStatus status, String paymentRef) {
        Settlement settlement = settlementRepository.findById(settlementId)
                .orElseThrow(() -> new RuntimeException("Settlement not found"));
        settlement.setStatus(status);
        if (paymentRef != null) settlement.setPaymentReference(paymentRef);
        return mapSettlement(settlementRepository.save(settlement));
    }
    @Async
    public void sendClaimNotification(ClaimResponse claim, String customerEmail,
            String customerName, String statusLabel) {
        if (customerEmail == null || customerEmail.isBlank()) return;
        try {
            String message = "Your insurance claim has been <strong>submitted successfully</strong>.<br><br>"
                    + "<strong>Claim Number:</strong> " + claim.getClaimNumber() + "<br>"
                    + "<strong>Claim Type:</strong> " + claim.getClaimType() + "<br>"
                    + "<strong>Amount Requested:</strong> Rs." + claim.getAmountRequested() + "<br>"
                    + "<strong>Status:</strong> " + claim.getStatus() + "<br><br>"
                    + "Our team will review your claim and get back to you shortly.";
            Map<String, Object> notif = new HashMap<>();
            notif.put("userId", claim.getCustomerId());
            notif.put("recipientEmail", customerEmail);
            notif.put("recipientName", customerName != null ? customerName : "Valued Customer");
            notif.put("title", "Claim Submitted — " + claim.getClaimType());
            notif.put("subject", "Claim Submitted — " + claim.getClaimNumber());
            notif.put("message", message);
            notif.put("category", "CLAIM_SUBMITTED");
            notif.put("relatedEntityId", claim.getClaimNumber());
            notif.put("relatedPage", "/claims");
            notif.put("channel", "EMAIL");
            notificationClient.sendNotification(notif);
            Map<String, Object> adjNotif = new HashMap<>();
            adjNotif.put("userId", claim.getCustomerId());
            adjNotif.put("recipientEmail", customerEmail);
            adjNotif.put("recipientName", customerName != null ? customerName : "Valued Customer");
            adjNotif.put("title", "New Claim Submitted — " + claim.getClaimNumber());
            adjNotif.put("subject", "New claim awaiting review: " + claim.getClaimNumber());
            adjNotif.put("message", "A new <strong>" + claim.getClaimType() + "</strong> claim has been submitted by a policyholder."
                + "<br><strong>Claim Number:</strong> " + claim.getClaimNumber()
                + "<br><strong>Amount:</strong> Rs." + claim.getAmountRequested()
                + "<br><br>Please review the claim in the Claims section.");
            adjNotif.put("category", "CLAIM_SUBMITTED");
            adjNotif.put("receiverRole", "CLAIMS_ADJUSTER");
            adjNotif.put("relatedEntityId", claim.getClaimNumber());
            adjNotif.put("relatedPage", "/claims");
            adjNotif.put("channel", "EMAIL");
            notificationClient.sendNotification(adjNotif);
            Map<String, Object> adminNotif = new HashMap<>(adjNotif);
            adminNotif.put("receiverRole", "ADMIN");
            adminNotif.put("title", "New Claim: " + claim.getClaimNumber());
            notificationClient.sendNotification(adminNotif);
        } catch (Exception e) {
            log.warn("Failed to send claim notification: {}", e.getMessage());
        }
    }
    @Async
    public void sendClaimStatusNotification(ClaimResponse claim, String customerEmail,
            String customerName, String status, String rejectionReason) {
        if (customerEmail == null || customerEmail.isBlank()) return;
        try {
            boolean approved = "APPROVED".equals(status);
            String message = "Your claim <strong>" + claim.getClaimNumber()
                    + "</strong> has been <strong>" + status + "</strong>.<br><br>"
                    + "<strong>Amount Requested:</strong> Rs." + claim.getAmountRequested() + "<br>";
            if (!approved && rejectionReason != null)
                message += "<strong>Rejection Reason:</strong> " + rejectionReason + "<br>";
            if (approved)
                message += "<br>Our team will process the settlement shortly.";
            Map<String, Object> notif = new HashMap<>();
            notif.put("userId", claim.getCustomerId());
            notif.put("recipientEmail", customerEmail);
            notif.put("recipientName", customerName != null ? customerName : "Valued Customer");
            notif.put("title", "Claim " + status + " — " + claim.getClaimNumber());
            notif.put("subject", "Claim " + status + " — " + claim.getClaimNumber());
            notif.put("message", message);
            notif.put("category", approved ? "CLAIM_APPROVED" : "CLAIM_REJECTED");
            notif.put("relatedEntityId", claim.getClaimNumber());
            notif.put("relatedPage", "/claims");
            notif.put("channel", "EMAIL");
            notificationClient.sendNotification(notif);
        } catch (Exception e) {
            log.warn("Failed to send claim status notification: {}", e.getMessage());
        }
    }
    @Async
    public void sendSettlementNotification(SettlementResponse settlement,
            String customerEmail, String customerName, Long claimId) {
        if (customerEmail == null || customerEmail.isBlank()) return;
        try {
            String message = "Your claim has been <strong>settled</strong>.<br><br>"
                    + "<strong>Claim ID:</strong> " + claimId + "<br>"
                    + "<strong>Amount Approved:</strong> Rs." + settlement.getAmountApproved() + "<br>"
                    + "<strong>Settlement Date:</strong> " + settlement.getSettlementDate() + "<br>"
                    + "The amount will be credited to your registered account.";
            Map<String, Object> notif = new HashMap<>();
            notif.put("userId", claimId);
            notif.put("recipientEmail", customerEmail);
            notif.put("recipientName", customerName != null ? customerName : "Valued Customer");
            notif.put("title", "Settlement Processed — Rs." + settlement.getAmountApproved());
            notif.put("subject", "Claim Settled — Rs." + settlement.getAmountApproved());
            notif.put("message", message);
            notif.put("category", "CLAIM_SETTLED");
            notif.put("relatedPage", "/claims");
            notif.put("channel", "EMAIL");
            notificationClient.sendNotification(notif);
        } catch (Exception e) {
            log.warn("Failed to send settlement notification: {}", e.getMessage());
        }
    }
    private ClaimResponse mapToResponse(Claim c) {
        return ClaimResponse.builder()
                .id(c.getId())
                .claimNumber(c.getClaimNumber())
                .policyId(c.getPolicyId())
                .customerId(c.getCustomerId())
                .assignedAdjusterId(c.getAssignedAdjusterId())
                .submittedByUserId(c.getSubmittedByUserId())
                .claimType(c.getClaimType().name())
                .claimDate(c.getClaimDate().toString())
                .incidentDescription(c.getIncidentDescription())
                .amountRequested(c.getAmountRequested())
                .status(c.getStatus().name())
                .rejectionReason(c.getRejectionReason())
                .hasDocument(c.getDocumentPath() != null)
                .createdAt(c.getCreatedAt() != null ? c.getCreatedAt().toString() : null)
                .build();
    }
    private SettlementResponse mapSettlement(Settlement s) {
        return SettlementResponse.builder()
                .id(s.getId())
                .claimId(s.getClaimId())
                .amountApproved(s.getAmountApproved())
                .approvedBy(s.getApprovedBy())
                .settlementDate(s.getSettlementDate().toString())
                .status(s.getStatus().name())
                .paymentReference(s.getPaymentReference())
                .remarks(s.getRemarks())
                .build();
    }
}
