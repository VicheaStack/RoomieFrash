//package org.roomrental.group.RoomieHub;
//
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.roomrental.group.RoomieHub.booking.Booking;
//import org.roomrental.group.RoomieHub.booking.BookingRepository;
//import org.roomrental.group.RoomieHub.booking.BookingServiceImpl;
//import org.roomrental.group.RoomieHub.booking.BookingStatus;
//import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;
//import org.roomrental.group.RoomieHub.room.Room;
//import org.roomrental.group.RoomieHub.room.RoomRepository;
//import org.roomrental.group.RoomieHub.room.RoomStatus;
//import org.roomrental.group.RoomieHub.user.User;
//import org.roomrental.group.RoomieHub.user.UserRepository;
//import org.roomrental.group.RoomieHub.user.UserRole;
//
//import java.time.LocalDate;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class BookingServiceImplTest {
//
//    @Mock
//    private BookingRepository bookingRepository;
//
//    @Mock
//    private RoomRepository roomRepository;
//
//    @Mock
//    private UserRepository userRepository;
//
//    @InjectMocks
//    private BookingServiceImpl bookingService;
//
//    // ========== CREATE ==========
//
//    @Test
//    void create_Success() {
//        // Arrange
//        User renter = new User();
//        renter.setUserId(10L);
//        renter.setRole(UserRole.RENTER);
//
//        Room room = new Room();
//        room.setRoomId(5L);
//        room.setStatus(RoomStatus.AVAILABLE);
//        room.setPricePerNight(100.0);
//
//        Booking booking = new Booking();
//        booking.setStartDate(LocalDate.now().plusDays(1));
//        booking.setEndDate(LocalDate.now().plusDays(4)); // 3 nights
//
//        when(userRepository.findById(10L)).thenReturn(Optional.of(renter));
//        when(roomRepository.findById(5L)).thenReturn(Optional.of(room));
//        when(bookingRepository.existsOverlappingBooking(eq(5L), any(), any())).thenReturn(false);
//        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
//            Booking b = inv.getArgument(0);
//            b.setBookingId(100L);
//            return b;
//        });
//
//        // Act
//        Booking result = bookingService.create(booking, 5L, 10L);
//
//        // Assert
//        assertNotNull(result.getBookingId());
//        assertEquals(3, result.getTotalNights());
//        assertEquals(300.0, result.getTotalAmount());
//        assertEquals(BookingStatus.PENDING, result.getStatus());
//        assertEquals(renter, result.getRenter());
//        assertEquals(room, result.getRoom());
//
//        verify(bookingRepository).save(booking);
//    }
//
//    @Test
//    void create_UserIsNotRenter_ThrowsException() {
//        User owner = new User();
//        owner.setUserId(10L);
//        owner.setRole(UserRole.OWNER);
//
//        when(userRepository.findById(10L)).thenReturn(Optional.of(owner));
//
//        Booking booking = new Booking();
//        booking.setStartDate(LocalDate.now().plusDays(1));
//        booking.setEndDate(LocalDate.now().plusDays(3));
//
//        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
//                () -> bookingService.create(booking, 5L, 10L));
//
//        assertTrue(ex.getMessage().contains("Only tenants can book rooms"));
//    }
//
//    @Test
//    void create_RoomNotAvailable_ThrowsException() {
//        User renter = new User();
//        renter.setUserId(10L);
//        renter.setRole(UserRole.RENTER);
//
//        Room room = new Room();
//        room.setRoomId(5L);
//        room.setStatus(RoomStatus.BOOKED); // not available
//
//        when(userRepository.findById(10L)).thenReturn(Optional.of(renter));
//        when(roomRepository.findById(5L)).thenReturn(Optional.of(room));
//
//        Booking booking = new Booking();
//        booking.setStartDate(LocalDate.now().plusDays(1));
//        booking.setEndDate(LocalDate.now().plusDays(3));
//
//        assertThrows(ResourceNotFoundException.class,
//                () -> bookingService.create(booking, 5L, 10L));
//    }
//
//    @Test
//    void create_OverlappingDates_ThrowsException() {
//        User renter = new User();
//        renter.setUserId(10L);
//        renter.setRole(UserRole.RENTER);
//
//        Room room = new Room();
//        room.setRoomId(5L);
//        room.setStatus(RoomStatus.AVAILABLE);
//        room.setPricePerNight(80.0);
//
//        when(userRepository.findById(10L)).thenReturn(Optional.of(renter));
//        when(roomRepository.findById(5L)).thenReturn(Optional.of(room));
//        when(bookingRepository.existsOverlappingBooking(anyLong(), any(), any())).thenReturn(true);
//
//        Booking booking = new Booking();
//        booking.setStartDate(LocalDate.now().plusDays(2));
//        booking.setEndDate(LocalDate.now().plusDays(5));
//
//        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
//                () -> bookingService.create(booking, 5L, 10L));
//
//        assertEquals("Room is already booked for the selected dates", ex.getMessage());
//    }
//
//    @Test
//    void create_EndDateBeforeStartDate_ThrowsException() {
//        User renter = new User();
//        renter.setUserId(10L);
//        renter.setRole(UserRole.RENTER);
//
//        Room room = new Room();
//        room.setRoomId(5L);
//        room.setStatus(RoomStatus.AVAILABLE);
//
//        when(userRepository.findById(10L)).thenReturn(Optional.of(renter));
//        when(roomRepository.findById(5L)).thenReturn(Optional.of(room));
//
//        Booking booking = new Booking();
//        booking.setStartDate(LocalDate.now().plusDays(5));
//        booking.setEndDate(LocalDate.now().plusDays(2)); // invalid
//
//        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
//                () -> bookingService.create(booking, 5L, 10L));
//
//        assertEquals("End date must be after start date", ex.getMessage());
//    }
//
//    // ========== FIND BY ID ==========
//
//    @Test
//    void findById_Success() {
//        Booking booking = new Booking();
//        booking.setBookingId(1L);
//
//        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
//
//        Booking result = bookingService.findById(1L);
//        assertEquals(1L, result.getBookingId());
//    }
//
//    @Test
//    void findById_NotFound_ThrowsException() {
//        when(bookingRepository.findById(99L)).thenReturn(Optional.empty());
//
//        assertThrows(ResourceNotFoundException.class, () -> bookingService.findById(99L));
//    }
//}