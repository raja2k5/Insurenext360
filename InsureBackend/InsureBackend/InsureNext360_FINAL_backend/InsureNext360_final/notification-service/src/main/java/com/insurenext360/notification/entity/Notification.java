package com.insurenext360.notification.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "notifications")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long userId;
    private String recipientEmail;
    private String recipientName;
    private String title;
    @Column(nullable = false)
    private String subject;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;
    private String receiverRole;
    private String relatedEntityId;
    private String relatedPage;
    @Builder.Default
    private boolean isRead = false;
    @Enumerated(EnumType.STRING)
    private NotificationCategory category;
    @Enumerated(EnumType.STRING)
    private NotificationChannel channel;
    @Enumerated(EnumType.STRING)
    private NotificationStatus status;
    private String errorMessage;
    @Column(updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime sentAt;
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) status = NotificationStatus.PENDING;
        if (channel == null) channel = NotificationChannel.EMAIL;
        if (!isRead) isRead = false;
    }
    public enum NotificationCategory {
        CLAIM_SUBMITTED, CLAIM_APPROVED, CLAIM_REJECTED, CLAIM_SETTLED,
        CLAIM_UNDER_REVIEW, CLAIM_DOCUMENTS_REQUIRED,
        POLICY_CREATED, POLICY_RENEWED, POLICY_CANCELLED,
        POLICY_EXPIRY_REMINDER, POLICY_PENDING_REVIEW,
        POLICY_APPROVED, POLICY_REJECTED, POLICY_ACTIVATED,
        PAYMENT_DUE, PAYMENT_RECEIVED, PAYMENT_FAILED, PAYMENT_REFUNDED,
        KYC_UPLOADED, KYC_VERIFIED, KYC_REJECTED,
        ACCOUNT_CREATED, PASSWORD_CHANGED,
        COMPLIANCE_REPORT_GENERATED, COMPLIANCE_REPORT_SUBMITTED, COMPLIANCE_REPORT_APPROVED,
        CUSTOMER_CREATED, STAFF_APPOINTED, GENERAL
    }
    public enum NotificationChannel {
        EMAIL, SMS, IN_APP
    }
    public enum NotificationStatus {
        PENDING, SENT, FAILED, SKIPPED
    }
}
