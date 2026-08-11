package org.roomrental.group.RoomieHub;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;
import org.roomrental.group.RoomieHub.notification.Notification;
import org.roomrental.group.RoomieHub.notification.NotificationRepository;
import org.roomrental.group.RoomieHub.notification.NotificationServiceImpl;
import org.roomrental.group.RoomieHub.user.User;
import org.roomrental.group.RoomieHub.user.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    @Test
    void create_Success() {
        User user = new User();
        user.setUserId(1L);

        Notification notification = new Notification();
        notification.setTitle("New Booking");
        notification.setMessage("You have a new booking request");
        notification.setType("BOOKING");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> {
            Notification n = inv.getArgument(0);
            n.setNotificationId(20L);
            return n;
        });

        Notification result = notificationService.create(notification, 1L); // adjust signature

        assertNotNull(result.getNotificationId());
        assertEquals("New Booking", result.getTitle());
        verify(notificationRepository).save(any());
    }

//    @Test
//    void findById_Success() {
//        Notification notification = new Notification();
//        notification.setNotificationId(1L);
//
//        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));
//
//        Notification result = notificationService.find(1L);
//        assertEquals(1L, result.getNotificationId());
//    }

//    @Test
//    void findById_NotFound() {
//        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());
//        assertThrows(ResourceNotFoundException.class, () -> notificationService.findById(99L));
//    }
//
//    @Test
//    void markAsRead_Success() {
//        Notification notification = new Notification();
//        notification.setNotificationId(1L);
//        notification.setIsRead(false);
//
//        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));
//        when(notificationRepository.save(any())).thenReturn(notification);
//
//        notificationService.markAsRead(1L); // adjust method name if different
//
//        assertTrue(notification.getIsRead());
//        verify(notificationRepository).save(notification);
//    }
}