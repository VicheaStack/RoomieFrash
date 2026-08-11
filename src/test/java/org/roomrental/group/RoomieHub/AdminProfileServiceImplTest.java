package org.roomrental.group.RoomieHub;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.roomrental.group.RoomieHub.adminProfile.AdminProfile;
import org.roomrental.group.RoomieHub.adminProfile.AdminProfileRepository;
import org.roomrental.group.RoomieHub.adminProfile.AdminProfileServiceImpl;
import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminProfileServiceImplTest {

    @Mock
    private AdminProfileRepository adminProfileRepository;

    @InjectMocks
    private AdminProfileServiceImpl adminProfileService;

    @Test
    void create_Success() {
        AdminProfile profile = new AdminProfile();
        profile.setUsername("superadmin");

        when(adminProfileRepository.save(any(AdminProfile.class))).thenAnswer(inv -> {
            AdminProfile p = inv.getArgument(0);
            return p;
        });

        AdminProfile result = adminProfileService.create(profile);
        assertEquals("superadmin", result.getUsername());
        verify(adminProfileRepository).save(profile);
    }

    @Test
    void findById_Success() {
        AdminProfile profile = new AdminProfile();
        when(adminProfileRepository.findById(1L)).thenReturn(Optional.of(profile));

        AdminProfile result = adminProfileService.findById(1L);
        assertNotNull(result);
    }

    @Test
    void findById_NotFound() {
        when(adminProfileRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> adminProfileService.findById(99L));
    }
}