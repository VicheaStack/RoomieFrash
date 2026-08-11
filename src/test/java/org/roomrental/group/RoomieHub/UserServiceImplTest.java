package org.roomrental.group.RoomieHub;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;
import org.roomrental.group.RoomieHub.user.User;
import org.roomrental.group.RoomieHub.user.UserRepository;
import org.roomrental.group.RoomieHub.user.UserRole;
import org.roomrental.group.RoomieHub.user.UserServiceImpl;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    // ========== CREATE ==========

    @Test
    void create_Success() {
        User user = new User();
        user.setEmail("john@example.com");
        user.setPhoneNumber("+1234567890");
        user.setPassword("secret123");
        user.setFirstName("John");
        user.setLastName("Doe");

        when(userRepository.existsByEmail(user.getEmail())).thenReturn(false);
        when(userRepository.existsByPhoneNumber(user.getPhoneNumber())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setUserId(1L);
            return u;
        });

        User result = userService.create(user, UserRole.OWNER);

        assertNotNull(result.getUserId());
        assertEquals(UserRole.OWNER, result.getRole());
        assertEquals("john@example.com", result.getEmail());

        verify(userRepository).existsByEmail("john@example.com");
        verify(userRepository).existsByPhoneNumber("+1234567890");
        verify(userRepository).save(user);
    }

    @Test
    void create_PasswordBlank_ThrowsException() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("   ");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.create(user, UserRole.RENTER));

        assertEquals("Password cannot be empty", ex.getMessage());
        verifyNoInteractions(userRepository);
    }

    @Test
    void create_EmailAlreadyExists_ThrowsException() {
        User user = new User();
        user.setEmail("duplicate@example.com");
        user.setPhoneNumber("+111");
        user.setPassword("secret");

        when(userRepository.existsByEmail(user.getEmail())).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.create(user, UserRole.RENTER));

        assertTrue(ex.getMessage().contains("already exists"));
        verify(userRepository).existsByEmail(user.getEmail());
        verify(userRepository, never()).save(any());
    }

    // ========== FIND BY ID ==========

    @Test
    void findById_Success() {
        User user = new User();
        user.setUserId(1L);
        user.setEmail("test@example.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        User result = userService.findById(1L);

        assertEquals(1L, result.getUserId());
        assertEquals("test@example.com", result.getEmail());
    }

    @Test
    void findById_NotFound_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.findById(99L));
    }

    // ========== DELETE ==========

    @Test
    void deleteById_Success() {
        User user = new User();
        user.setUserId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteById(1L);

        verify(userRepository).delete(user);
    }

    @Test
    void deleteById_NotFound_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.deleteById(99L));
    }
}