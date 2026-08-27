package org.roomrental.group.RoomieHub.booking;

import lombok.extern.slf4j.Slf4j;
import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;
import org.roomrental.group.RoomieHub.room.Room;
import org.roomrental.group.RoomieHub.room.RoomRepository;
import org.roomrental.group.RoomieHub.user.User;
import org.roomrental.group.RoomieHub.user.UserRepository;
import org.roomrental.group.RoomieHub.user.UserRole;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
@Slf4j
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    public BookingServiceImpl(
            BookingRepository bookingRepository,
            RoomRepository roomRepository,
            UserRepository userRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Booking create(
            Booking booking,
            Long roomId,
            Long renterId
    ) {

        if (booking == null) {
            throw new IllegalArgumentException(
                    "Booking data must not be null"
            );
        }

        if (roomId == null) {
            throw new IllegalArgumentException(
                    "Room ID is required"
            );
        }

        if (renterId == null) {
            throw new IllegalArgumentException(
                    "Renter ID is required"
            );
        }

        if (booking.getStartDate() == null) {
            throw new IllegalArgumentException(
                    "Start date is required"
            );
        }

        if (booking.getEndDate() == null) {
            throw new IllegalArgumentException(
                    "End date is required"
            );
        }

        LocalDate startDate = booking.getStartDate();
        LocalDate endDate = booking.getEndDate();

        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException(
                    "End date must be after start date"
            );
        }

        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Start date cannot be in the past"
            );
        }

        User renter = userRepository.findById(renterId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Renter not found with id: " + renterId
                        )
                );

        if (renter.getRole() != UserRole.RENTER) {
            throw new IllegalArgumentException(
                    "Only renters can book rooms"
            );
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Room not found with id: " + roomId
                        )
                );

        if (room.getStatus() == null) {
            throw new IllegalArgumentException(
                    "Room does not have a valid status"
            );
        }

        if (!"AVAILABLE".equals(room.getStatus().name())) {
            throw new IllegalArgumentException(
                    "Room is not available"
            );
        }

        if (bookingRepository.existsOverlappingBooking(
                roomId,
                startDate,
                endDate
        )) {
            throw new IllegalArgumentException(
                    "Room is already booked for the selected dates"
            );
        }

        long nights = ChronoUnit.DAYS.between(
                startDate,
                endDate
        );

        if (nights <= 0) {
            throw new IllegalArgumentException(
                    "Booking must be at least one night"
            );
        }

        Double pricePerNight = room.getPricePerNight();

        if (pricePerNight == null || pricePerNight < 0) {
            throw new IllegalArgumentException(
                    "Room has an invalid price"
            );
        }

        booking.setRenter(renter);
        booking.setRoom(room);
        booking.setPricePerNight(pricePerNight);
        booking.setTotalNights((int) nights);
        booking.setTotalAmount(nights * pricePerNight);
        booking.setStatus(BookingStatus.PENDING);

        Booking saved = bookingRepository.save(booking);

        log.info(
                "Booking created: id={}, room={}, renter={}",
                saved.getBookingId(),
                roomId,
                renterId
        );

        return saved;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "bookings", key = "#id")
    public Booking update(
            Booking booking,
            Long id
    ) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Booking ID is required"
            );
        }

        if (booking == null) {
            throw new IllegalArgumentException(
                    "Booking data must not be null"
            );
        }

        Booking existing = bookingRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id: " + id
                        )
                );

        LocalDate startDate =
                booking.getStartDate() != null
                        ? booking.getStartDate()
                        : existing.getStartDate();

        LocalDate endDate =
                booking.getEndDate() != null
                        ? booking.getEndDate()
                        : existing.getEndDate();

        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException(
                    "End date must be after start date"
            );
        }

        Room room = existing.getRoom();

        if (room == null) {
            throw new ResourceNotFoundException(
                    "Room associated with booking was not found"
            );
        }

        boolean datesChanged =
                !startDate.equals(existing.getStartDate())
                        || !endDate.equals(existing.getEndDate());

        if (datesChanged &&
                bookingRepository.existsOverlappingBooking(
                        room.getRoomId(),
                        startDate,
                        endDate
                )) {

            throw new IllegalArgumentException(
                    "Room is already booked for the selected dates"
            );
        }

        existing.setStartDate(startDate);
        existing.setEndDate(endDate);

        if (booking.getSpecialRequests() != null) {
            existing.setSpecialRequests(
                    booking.getSpecialRequests()
            );
        }

        long nights = ChronoUnit.DAYS.between(
                startDate,
                endDate
        );

        Double price = room.getPricePerNight();

        if (price == null || price < 0) {
            throw new IllegalArgumentException(
                    "Room has an invalid price"
            );
        }

        existing.setPricePerNight(price);
        existing.setTotalNights((int) nights);
        existing.setTotalAmount(nights * price);

        return bookingRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "bookings", key = "#id")
    public Booking findById(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Booking ID is required"
            );
        }

        return bookingRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id: " + id
                        )
                );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Booking> findAll(
            Pageable pageable,
            Authentication authentication
    ) {

        User user = getCurrentUser(authentication);

        return switch (user.getRole()) {

            case ADMIN ->
                    bookingRepository.findAllWithRelations(
                            pageable
                    );

            case OWNER ->
                    bookingRepository.findByRoom_Owner(
                            user,
                            pageable
                    );

            case RENTER ->
                    bookingRepository.findByRenter(
                            user,
                            pageable
                    );
        };
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Booking ID is required"
            );
        }

        if (!bookingRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Booking not found with id: " + id
            );
        }

        bookingRepository.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "bookings", key = "#bookingId")
    public Booking approve(
            Long bookingId,
            Authentication authentication
    ) {

        Booking booking =
                getBookingForOwner(
                        bookingId,
                        authentication
                );

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only PENDING bookings can be approved"
            );
        }

        booking.setStatus(
                BookingStatus.CONFIRMED
        );

        return bookingRepository.save(booking);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "bookings", key = "#bookingId")
    public Booking reject(
            Long bookingId,
            String cancellationReason,
            Authentication authentication
    ) {

        Booking booking =
                getBookingForOwner(
                        bookingId,
                        authentication
                );

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only PENDING bookings can be rejected"
            );
        }

        booking.setStatus(
                BookingStatus.CANCELLED
        );

        if (cancellationReason != null &&
                !cancellationReason.trim().isEmpty()) {

            booking.setCancellationReason(
                    cancellationReason.trim()
            );
        }

        booking.setCancelledAt(
                LocalDateTime.now()
        );

        return bookingRepository.save(booking);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "bookings", key = "#bookingId")
    public Booking complete(
            Long bookingId,
            Authentication authentication
    ) {

        Booking booking =
                getBookingForOwner(
                        bookingId,
                        authentication
                );

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "Only CONFIRMED bookings can be completed"
            );
        }

        booking.setStatus(
                BookingStatus.COMPLETED
        );

        return bookingRepository.save(booking);
    }

    private Booking getBookingForOwner(
            Long bookingId,
            Authentication authentication
    ) {

        User currentUser =
                getCurrentUser(authentication);

        if (currentUser.getRole() != UserRole.OWNER &&
                currentUser.getRole() != UserRole.ADMIN) {

            throw new AccessDeniedException(
                    "Only owners can manage bookings"
            );
        }

        Booking booking =
                bookingRepository.findById(bookingId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Booking not found with id: "
                                                + bookingId
                                )
                        );

        // ADMIN can manage any booking.
        if (currentUser.getRole() == UserRole.ADMIN) {
            return booking;
        }

        Room room = booking.getRoom();

        if (room == null ||
                room.getOwner() == null ||
                !room.getOwner()
                        .getUserId()
                        .equals(currentUser.getUserId())) {

            throw new AccessDeniedException(
                    "You do not own this booking"
            );
        }

        return booking;
    }

    private User getCurrentUser(
            Authentication authentication
    ) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "Authentication required"
            );
        }

        String email = extractEmail(authentication);

        if (email == null || email.isBlank()) {

            log.error(
                    "Unable to determine authenticated user's email. " +
                            "Authentication type={}, name={}, principal={}",
                    authentication.getClass().getName(),
                    authentication.getName(),
                    authentication.getPrincipal()
            );

            throw new ResourceNotFoundException(
                    "Authenticated user email could not be determined"
            );
        }

        log.debug(
                "Looking up authenticated application user by email: {}",
                email
        );

        return userRepository.findByEmail(email)
                .orElseThrow(() -> {

                    log.error(
                            "Authenticated user not found for email: {}",
                            email
                    );

                    return new ResourceNotFoundException(
                            "Authenticated user not found"
                    );
                });
    }

    private String extractEmail(
            Authentication authentication
    ) {


        if (authentication.getPrincipal()
                instanceof OAuth2User oauth2User) {

            Object email = oauth2User.getAttributes()
                    .get("email");

            if (email != null) {
                return email.toString();
            }
        }

        String name = authentication.getName();

        if (name != null && !name.isBlank()) {
            return name;
        }

        return null;
    }
}