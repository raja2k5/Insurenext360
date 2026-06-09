package com.insurenext360.notification.controller;
import com.insurenext360.notification.dto.NotificationDto.*;
import com.insurenext360.notification.entity.Notification;
import com.insurenext360.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;
    @PostMapping("/send")
    public ResponseEntity<NotificationResponse> sendNotification(
            @Valid @RequestBody SendNotificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(notificationService.sendNotification(request));
    }
    @GetMapping("/me")
    public ResponseEntity<List<NotificationResponse>> getMyNotifications(
            @RequestParam Long userId,
            @RequestParam(required = false, defaultValue = "") String role) {
        return ResponseEntity.ok(notificationService.getNotificationsForUser(userId, role));
    }
    @GetMapping("/me/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(
            @RequestParam Long userId,
            @RequestParam(required = false, defaultValue = "") String role) {
        long count = notificationService.getUnreadCountForUser(userId, role);
        return ResponseEntity.ok(Map.of("count", count));
    }
    @PutMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ResponseEntity.ok().build();
    }
    @PutMapping("/me/read-all")
    public ResponseEntity<Void> markAllAsRead(
            @RequestParam Long userId,
            @RequestParam(required = false, defaultValue = "") String role) {
        notificationService.markAllAsRead(userId, role);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(notificationService.getNotificationsByUser(userId));
    }
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CLAIMS_ADJUSTER', 'UNDERWRITER', 'COMPLIANCE_OFFICER', 'POLICYHOLDER')")
    public ResponseEntity<List<NotificationResponse>> getAllNotifications() {
        return ResponseEntity.ok(notificationService.getAllNotifications());
    }
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<NotificationResponse>> getByStatus(
            @PathVariable Notification.NotificationStatus status) {
        return ResponseEntity.ok(notificationService.getNotificationsByStatus(status));
    }
    @PostMapping("/{id}/retry")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<NotificationResponse> retryFailedNotification(
            @PathVariable Long id) {
        return ResponseEntity.ok(notificationService.retryFailedNotification(id));
    }
}
