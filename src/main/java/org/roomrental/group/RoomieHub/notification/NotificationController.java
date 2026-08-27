package org.roomrental.group.RoomieHub.notification;

import org.roomrental.group.RoomieHub.user.User;
import org.roomrental.group.RoomieHub.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final NotificationMapper notificationMapper;
    private final UserRepository userRepository;

    public NotificationController(
            NotificationService notificationService,
            NotificationMapper notificationMapper,
            UserRepository userRepository) {
        this.notificationService = notificationService;
        this.notificationMapper = notificationMapper;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<Page<NotificationResponseDTO>> getMyNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);
        Pageable pageable = PageRequest.of(page, size);

        Page<NotificationResponseDTO> result = notificationService
                .getMyNotifications(userId, pageable)
                .map(notificationMapper::toDTO);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount(Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        return ResponseEntity.ok(notificationService.getUnreadCount(userId));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);
        notificationService.markAsRead(id, userId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        notificationService.markAllAsRead(userId);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        notificationService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<NotificationResponseDTO> create(
            @RequestBody NotificationRequestDTO dto) {

        Notification created = notificationService.create(
                dto.userId(),
                dto.type(),
                dto.title(),
                dto.message(),
                dto.actionUrl()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(notificationMapper.toDTO(created));
    }

    private Long getCurrentUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("User is not authenticated");
        }

        if (authentication.getPrincipal() instanceof OAuth2User oauth2User) {
            String email = oauth2User.getAttribute("email");

            if (email == null || email.isBlank()) {
                throw new IllegalStateException("Authenticated Keycloak user has no email");
            }

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new IllegalStateException(
                            "RoomieHub user not found for email: " + email));

            return user.getUserId();
        }

        throw new IllegalStateException(
                "Unsupported authentication principal: " +
                        authentication.getPrincipal().getClass().getName());
    }
}