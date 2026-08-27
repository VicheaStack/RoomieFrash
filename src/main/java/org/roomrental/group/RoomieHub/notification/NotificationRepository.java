package org.roomrental.group.RoomieHub.notification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Get notifications of a user (newest first)
    Page<Notification> findByUser_UserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    // Count unread notifications
    long countByUser_UserIdAndIsReadFalse(Long userId);

    // Mark one notification as read
    @Modifying
    @Query("""
        UPDATE Notification n
        SET n.isRead = true, n.readAt = CURRENT_TIMESTAMP
        WHERE n.notificationId = :id AND n.user.userId = :userId
        """)
    int markAsRead(@Param("id") Long id, @Param("userId") Long userId);

    // Mark all notifications of a user as read
    @Modifying
    @Query("""
        UPDATE Notification n
        SET n.isRead = true, n.readAt = CURRENT_TIMESTAMP
        WHERE n.user.userId = :userId AND n.isRead = false
        """)
    int markAllAsRead(@Param("userId") Long userId);
}