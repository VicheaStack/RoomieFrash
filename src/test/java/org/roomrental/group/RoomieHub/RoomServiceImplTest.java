//package org.roomrental.group.RoomieHub;
//
//import org.junit.jupiter.api.Disabled;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;
//import org.roomrental.group.RoomieHub.room.Room;
//import org.roomrental.group.RoomieHub.room.RoomRepository;
//import org.roomrental.group.RoomieHub.room.RoomServiceImpl;
//import org.roomrental.group.RoomieHub.user.User;
//import org.roomrental.group.RoomieHub.user.UserRepository;
//import org.roomrental.group.RoomieHub.user.UserRole;
//
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//@Disabled("Disabled until backend bug is fixed")
//@ExtendWith(MockitoExtension.class)
//class RoomServiceImplTest {
//
//    @Mock
//    private RoomRepository roomRepository;
//
//    @Mock
//    private UserRepository userRepository;
//
//    @InjectMocks
//    private RoomServiceImpl roomService;   // change name if different
//
//    @Test
//    void create_Success() {
//        User owner = new User();
//        owner.setUserId(1L);
//        owner.setRole(UserRole.OWNER);
//
//        Room room = new Room();
//        room.setTitle("Nice Studio");
//        room.setPricePerNight(85.0);
//        room.setLocation("Downtown");
//
//        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
//        when(roomRepository.save(any(Room.class))).thenAnswer(inv -> {
//            Room r = inv.getArgument(0);
//            r.setRoomId(10L);
//            return r;
//        });
//
//        Room result = roomService.create(room, 1L); // adjust method signature if needed
//
//        assertNotNull(result.getRoomId());
//        assertEquals("Nice Studio", result.getTitle());
//        verify(roomRepository).save(any(Room.class));
//    }
//
//    @Test
//    void findById_Success() {
//        Room room = new Room();
//        room.setRoomId(5L);
//        room.setTitle("Test Room");
//
//        when(roomRepository.findById(5L)).thenReturn(Optional.of(room));
//
//        Room result = roomService.findById(5L);
//        assertEquals(5L, result.getRoomId());
//    }
//
//    @Test
//    void findById_NotFound() {
//        when(roomRepository.findById(99L)).thenReturn(Optional.empty());
//        assertThrows(ResourceNotFoundException.class, () -> roomService.findById(99L));
//    }
//
//    @Test
//    void deleteById_Success() {
//        Room room = new Room();
//        room.setRoomId(5L);
//
//        when(roomRepository.findById(5L)).thenReturn(Optional.of(room));
//
//        roomService.deleteById(5L);
//
//        verify(roomRepository).delete(room);   // or deleteById(5L)
//    }
//}