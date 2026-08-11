package org.roomrental.group.RoomieHub;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.roomrental.group.RoomieHub.amenity.Amenity;
import org.roomrental.group.RoomieHub.amenity.AmenityRepository;
import org.roomrental.group.RoomieHub.amenity.AmenityServiceImpl;
import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AmenityServiceImplTest {

    @Mock
    private AmenityRepository amenityRepository;

    @InjectMocks
    private AmenityServiceImpl amenityService;

    @Test
    void create_Success() {
        Amenity amenity = new Amenity();
        amenity.setName("WiFi");
        amenity.setDescription("High speed internet");

        when(amenityRepository.save(any(Amenity.class))).thenAnswer(inv -> {
            Amenity a = inv.getArgument(0);
            a.setAmenityId(1L);
            return a;
        });

        Amenity result = amenityService.create(amenity);

        assertNotNull(result.getAmenityId());
        assertEquals("WiFi", result.getName());
        verify(amenityRepository).save(amenity);
    }

    @Test
    void findById_Success() {
        Amenity amenity = new Amenity();
        amenity.setAmenityId(1L);
        amenity.setName("Parking");

        when(amenityRepository.findById(1L)).thenReturn(Optional.of(amenity));

        Amenity result = amenityService.findById(1L);
        assertEquals("Parking", result.getName());
    }

    @Test
    void findById_NotFound() {
        when(amenityRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> amenityService.findById(99L));
    }

    @Test
    void deleteById_Success() {
        when(amenityRepository.existsById(1L)).thenReturn(true);
        amenityService.deleteById(1L);
        verify(amenityRepository).deleteById(1L);
    }

    @Test
    void deleteById_NotFound() {
        when(amenityRepository.existsById(99L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> amenityService.deleteById(99L));
    }
}