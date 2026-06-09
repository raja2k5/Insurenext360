package com.insurenext360.notification.dto;
import com.insurenext360.notification.entity.Notification;
import jakarta.validation.constraints.*;
import lombok.*;
public class NotificationDto {
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SendNotificationRequest {
        @NotNull private Long userId;
        private String recipientEmail;
        private String recipientName;
        private String title;
        @NotBlank private String subject;
        @NotBlank private String message;
        private String receiverRole;
        private String relatedEntityId;
        private String relatedPage;
        private Notification.NotificationCategory category;
        private Notification.NotificationChannel channel;
    }
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class NotificationResponse {
        private Long id;
        private Long userId;
        private String recipientEmail;
        private String recipientName;
        private String title;
        private String subject;
        private String message;
        private String receiverRole;
        private String relatedEntityId;
        private String relatedPage;
        private boolean isRead;
        private String category;
        private String channel;
        private String status;
        private String errorMessage;
        private String createdAt;
        private String sentAt;
    }
}
