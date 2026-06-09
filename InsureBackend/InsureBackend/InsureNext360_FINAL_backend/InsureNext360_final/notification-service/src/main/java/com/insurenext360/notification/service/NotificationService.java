package com.insurenext360.notification.service;
import com.insurenext360.notification.dto.NotificationDto.*;
import com.insurenext360.notification.entity.Notification;
import com.insurenext360.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;
    @Transactional
    public NotificationResponse sendNotification(SendNotificationRequest request) {
        Notification notification = Notification.builder()
                .userId(request.getUserId())
                .recipientEmail(request.getRecipientEmail())
                .recipientName(request.getRecipientName())
                .title(request.getTitle() != null ? request.getTitle() : request.getSubject())
                .subject(request.getSubject())
                .message(request.getMessage())
                .receiverRole(request.getReceiverRole())
                .relatedEntityId(request.getRelatedEntityId())
                .relatedPage(request.getRelatedPage())
                .isRead(false)
                .category(request.getCategory() != null ? request.getCategory() : Notification.NotificationCategory.GENERAL)
                .channel(request.getChannel() != null ? request.getChannel() : Notification.NotificationChannel.EMAIL)
                .status(Notification.NotificationStatus.PENDING)
                .build();
        Notification saved = notificationRepository.save(notification);
        if (saved.getChannel() == Notification.NotificationChannel.EMAIL
                && saved.getRecipientEmail() != null && !saved.getRecipientEmail().isBlank()) {
            try {
                String htmlBody = emailService.buildHtmlEmail(
                        request.getRecipientName(),
                        request.getSubject(),
                        request.getMessage()
                );
                emailService.sendEmail(
                        request.getRecipientEmail(),
                        request.getRecipientName(),
                        request.getSubject(),
                        htmlBody
                );
                saved.setStatus(Notification.NotificationStatus.SENT);
                saved.setSentAt(LocalDateTime.now());
            } catch (Exception e) {
                saved.setStatus(Notification.NotificationStatus.FAILED);
                saved.setErrorMessage(e.getMessage());
                log.error("Email notification failed for userId {}: {}", request.getUserId(), e.getMessage());
            }
        } else {
            saved.setStatus(Notification.NotificationStatus.SENT);
            saved.setSentAt(LocalDateTime.now());
        }
        return mapToResponse(notificationRepository.save(saved));
    }
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsForUser(Long userId, String role) {
        return notificationRepository
                .findByUserIdOrReceiverRoleOrderByCreatedAtDesc(userId, role)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public long getUnreadCountForUser(Long userId, String role) {
        long byUserId = notificationRepository.countByUserIdAndIsReadFalse(userId);
        long byRole   = notificationRepository.countByReceiverRoleAndIsReadFalse(role);
        return byUserId + byRole;
    }
    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.markReadById(notificationId);
    }
    @Transactional
    public void markAllAsRead(Long userId, String role) {
        notificationRepository.markAllReadByUserId(userId);
        if (role != null && !role.isBlank()) {
            notificationRepository.markAllReadByRole(role);
        }
    }
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsByUser(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<NotificationResponse> getAllNotifications() {
        return notificationRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsByStatus(Notification.NotificationStatus status) {
        return notificationRepository.findByStatus(status)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }
    @Transactional
    public NotificationResponse retryFailedNotification(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        if (notification.getStatus() != Notification.NotificationStatus.FAILED) {
            throw new RuntimeException("Only FAILED notifications can be retried");
        }
        try {
            String htmlBody = emailService.buildHtmlEmail(
                    notification.getRecipientName(),
                    notification.getSubject(),
                    notification.getMessage()
            );
            emailService.sendEmail(notification.getRecipientEmail(), notification.getRecipientName(),
                    notification.getSubject(), htmlBody);
            notification.setStatus(Notification.NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
            notification.setErrorMessage(null);
        } catch (Exception e) {
            notification.setErrorMessage(e.getMessage());
        }
        return mapToResponse(notificationRepository.save(notification));
    }
    private NotificationResponse mapToResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .userId(n.getUserId())
                .recipientEmail(n.getRecipientEmail())
                .recipientName(n.getRecipientName())
                .title(n.getTitle() != null ? n.getTitle() : n.getSubject())
                .subject(n.getSubject())
                .message(n.getMessage())
                .receiverRole(n.getReceiverRole())
                .relatedEntityId(n.getRelatedEntityId())
                .relatedPage(n.getRelatedPage())
                .isRead(n.isRead())
                .category(n.getCategory() != null ? n.getCategory().name() : null)
                .channel(n.getChannel() != null ? n.getChannel().name() : null)
                .status(n.getStatus().name())
                .errorMessage(n.getErrorMessage())
                .createdAt(n.getCreatedAt() != null ? n.getCreatedAt().toString() : null)
                .sentAt(n.getSentAt() != null ? n.getSentAt().toString() : null)
                .build();
    }
}
