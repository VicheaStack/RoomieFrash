package org.roomrental.group.RoomieHub;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;
import org.roomrental.group.RoomieHub.ownerProfile.OwnerProfile;
import org.roomrental.group.RoomieHub.ownerProfile.OwnerProfileRepository;
import org.roomrental.group.RoomieHub.ownerProfile.OwnerProfileServiceImpl;
import org.roomrental.group.RoomieHub.user.User;
import org.roomrental.group.RoomieHub.user.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OwnerProfileServiceImplTest {

    @Mock
    private OwnerProfileRepository ownerProfileRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OwnerProfileServiceImpl ownerProfileService;

    @Test
    void create_Success() {
        User user = new User();
        user.setUserId(1L);

        OwnerProfile profile = new OwnerProfile();
        profile.setTotalListings(0);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(ownerProfileRepository.save(any(OwnerProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        OwnerProfile result = ownerProfileService.create( 1L); // adjust method name if different

        assertNotNull(result);
        verify(ownerProfileRepository).save(any());
    }

    @Test
    void findById_Success() {
        OwnerProfile profile = new OwnerProfile();
        when(ownerProfileRepository.findById(1L)).thenReturn(Optional.of(profile));

        OwnerProfile result = ownerProfileService.findById(1L);
        assertNotNull(result);
    }

    @Test
    void findById_NotFound() {
        when(ownerProfileRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> ownerProfileService.findById(99L));
    }
}