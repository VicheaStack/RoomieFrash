package org.roomrental.group.RoomieHub;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;
import org.roomrental.group.RoomieHub.photos.Photo;
import org.roomrental.group.RoomieHub.photos.PhotoRepository;
import org.roomrental.group.RoomieHub.photos.PhotoServiceImpl;
import org.roomrental.group.RoomieHub.room.Room;
import org.roomrental.group.RoomieHub.room.RoomRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PhotoServiceImplTest {

    @Mock
    private PhotoRepository photoRepository;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private PhotoServiceImpl photoService;

    @Test
    void create_Success() {
        Room room = new Room();
        room.setRoomId(1L);

        Photo photo = new Photo();
        photo.setPhotoUrl("https://example.com/photo.jpg");
        photo.setIsPrimary(true);

        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        when(photoRepository.save(any(Photo.class))).thenAnswer(inv -> {
            Photo p = inv.getArgument(0);
            p.setPhotoId(10L);
            return p;
        });

        Photo result = photoService.create(photo, 1L); // adjust method signature if needed

        assertNotNull(result.getPhotoId());
        assertEquals("https://example.com/photo.jpg", result.getPhotoUrl());
        verify(photoRepository).save(any());
    }

    @Test
    void findById_Success() {
        Photo photo = new Photo();
        photo.setPhotoId(5L);

        when(photoRepository.findById(5L)).thenReturn(Optional.of(photo));

        Photo result = photoService.findById(5L);
        assertEquals(5L, result.getPhotoId());
    }

    @Test
    void findById_NotFound() {
        when(photoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> photoService.findById(99L));
    }

    @Test
    void deleteById_Success() {
        Photo photo = new Photo();
        photo.setPhotoId(5L);

        when(photoRepository.findById(5L)).thenReturn(Optional.of(photo));

        photoService.deleteById(5L);

        verify(photoRepository).delete(photo);   // or deleteById(5L)
    }
}