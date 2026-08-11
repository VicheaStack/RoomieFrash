package org.roomrental.group.RoomieHub;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;
import org.roomrental.group.RoomieHub.favorite.Favorite;
import org.roomrental.group.RoomieHub.favorite.FavoriteRepository;
import org.roomrental.group.RoomieHub.favorite.FavoriteServiceImpl;
import org.roomrental.group.RoomieHub.room.Room;
import org.roomrental.group.RoomieHub.room.RoomRepository;
import org.roomrental.group.RoomieHub.user.User;
import org.roomrental.group.RoomieHub.user.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceImplTest {

    @Mock
    private FavoriteRepository favoriteRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private FavoriteServiceImpl favoriteService;

    @Test
    void addFavorite_Success() {
        User user = new User();
        user.setUserId(1L);
        Room room = new Room();
        room.setRoomId(5L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roomRepository.findById(5L)).thenReturn(Optional.of(room));
        when(favoriteRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // adjust method name according to your service
        favoriteService.addFavorite(1L, 5L);

        verify(favoriteRepository).save(any());
    }

    @Test
    void removeFavorite_Success() {
        Favorite favorite = new Favorite();
        // set id if needed

        when(favoriteRepository.findById(1L)).thenReturn(Optional.of(favorite));

        favoriteService.removeFavorite(1L);

        verify(favoriteRepository).delete(favorite);   // or deleteById depending on your code
    }
}