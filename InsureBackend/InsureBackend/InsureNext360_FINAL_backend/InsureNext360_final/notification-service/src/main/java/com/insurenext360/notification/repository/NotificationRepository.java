package com.insurenext360.notification.repository;
import com.insurenext360.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Notification> findByReceiverRoleOrderByCreatedAtDesc(String receiverRole);
    List<Notification> findByUserIdOrReceiverRoleOrderByCreatedAtDesc(Long userId, String receiverRole);
    List<Notification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId);
    List<Notification> findByReceiverRoleAndIsReadFalseOrderByCreatedAtDesc(String receiverRole);
    long countByUserIdAndIsReadFalse(Long userId);
    long countByReceiverRoleAndIsReadFalse(String receiverRole);
    List<Notification> findByStatus(Notification.NotificationStatus status);
    List<Notification> findByCategory(Notification.NotificationCategory category);
    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.userId = :userId")
    void markAllReadByUserId(Long userId);
    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.receiverRole = :role")
    void markAllReadByRole(String role);
    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.id = :id")
    void markReadById(Long id);
    List<Notification> findAllByOrderByCreatedAtDesc();
}
