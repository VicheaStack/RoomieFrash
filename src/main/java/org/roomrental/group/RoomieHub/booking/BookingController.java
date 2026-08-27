package org.roomrental.group.RoomieHub.booking;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private final BookingMapper bookingMapper;
    private final BookingService bookingService;

    public BookingController(BookingMapper bookingMapper, BookingService bookingService) {
        this.bookingMapper = bookingMapper;
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<BookingResponseDTO> create(@RequestBody BookingRequestDTO requestDTO) {
        Booking entity = bookingMapper.toEntity(requestDTO);
        Booking booking = bookingService.create(entity, requestDTO.roomId(), requestDTO.renterId());
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingMapper.toDTO(booking));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookingResponseDTO> update(
            @PathVariable Long id,
            @RequestBody BookingRequestDTO dto) {
        Booking entity = bookingMapper.toEntity(dto);
        Booking updated = bookingService.update(entity, id);
        return ResponseEntity.ok(bookingMapper.toDTO(updated));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(bookingMapper.toDTO(bookingService.findById(id)));
    }

    @GetMapping
    public ResponseEntity<Page<BookingResponseDTO>> findAll(
            Pageable pageable,
            Authentication authentication) {
        Page<BookingResponseDTO> page = bookingService.findAll(pageable, authentication)
                .map(bookingMapper::toDTO);
        return ResponseEntity.ok(page);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bookingService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<BookingResponseDTO> approve(
            @PathVariable Long id,
            Authentication authentication) {
        Booking booking = bookingService.approve(id, authentication);
        return ResponseEntity.ok(bookingMapper.toDTO(booking));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<BookingResponseDTO> reject(
            @PathVariable Long id,
            @RequestBody(required = false) RejectBookingRequestDTO request,
            Authentication authentication) {
        String reason = request != null ? request.cancellationReason() : null;
        Booking booking = bookingService.reject(id, reason, authentication);
        return ResponseEntity.ok(bookingMapper.toDTO(booking));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<BookingResponseDTO> complete(
            @PathVariable Long id,
            Authentication authentication) {
        Booking booking = bookingService.complete(id, authentication);
        return ResponseEntity.ok(bookingMapper.toDTO(booking));
    }
}