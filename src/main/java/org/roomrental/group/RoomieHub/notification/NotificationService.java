package org.roomrental.group.RoomieHub.notification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationService {

    Notification create(Long userId, String type, String title, String message, String actionUrl);
    Notification create(Notification notification, Long userId);
    Page<Notification> getMyNotifications(Long userId, Pageable pageable);
    long getUnreadCount(Long userId);
    void markAsRead(Long notificationId, Long userId);
    void markAllAsRead(Long userId);
    void deleteById(Long id);
}