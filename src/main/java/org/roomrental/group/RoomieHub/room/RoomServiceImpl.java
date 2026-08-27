package org.roomrental.group.RoomieHub.room;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.roomrental.group.RoomieHub.amenity.Amenity;
import org.roomrental.group.RoomieHub.amenity.AmenityRepository;
import org.roomrental.group.RoomieHub.booking.Booking;
import org.roomrental.group.RoomieHub.booking.BookingRepository;
import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;
import org.roomrental.group.RoomieHub.favorite.FavoriteRepository;
import org.roomrental.group.RoomieHub.photos.Photo;
import org.roomrental.group.RoomieHub.review.ReviewRepository;
import org.roomrental.group.RoomieHub.user.User;
import org.roomrental.group.RoomieHub.user.UserRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final AmenityRepository amenityRepository;
    private final FavoriteRepository favoriteRepository;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "roomId", "title", "pricePerNight", "location", "roomType",
            "maxOccupancy", "averageRating", "createdAt", "totalViews"
    );

    @Override
    @CacheEvict(value = "rooms", allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    public Room create(Room room, Long ownerId, List<Long> amenityIds) {
        if (ownerId == null) {
            throw new IllegalArgumentException("Owner ID must not be null");
        }

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with id: " + ownerId));

        if (roomRepository.existsByOwnerAndTitle(owner, room.getTitle())) {
            throw new IllegalArgumentException("Room already exists with this title for owner: " + room.getTitle());
        }

        room.setOwner(owner);
        room.setAmenities(resolveAmenities(amenityIds));

        Room saved = roomRepository.save(room);
        log.info("Room created with id: {} and {} amenities", saved.getRoomId(), saved.getAmenities().size());
        return saved;
    }

    @Override
    @CacheEvict(value = "rooms", key = "#id")
    public Room update(Long id, Room room) {
        Room existing = findById(id);

        existing.setTitle(room.getTitle());
        existing.setDescription(room.getDescription());
        existing.setPricePerNight(room.getPricePerNight());
        existing.setLocation(room.getLocation());
        existing.setLatitude(room.getLatitude());
        existing.setLongitude(room.getLongitude());
        existing.setRoomType(room.getRoomType());
        existing.setSizeSqft(room.getSizeSqft());
        existing.setMaxOccupancy(room.getMaxOccupancy());
        existing.setHasPrivateBathroom(room.getHasPrivateBathroom());
        existing.setIsFurnished(room.getIsFurnished());

        Room saved = roomRepository.save(existing);
        log.info("Room updated: {}", saved.getRoomId());
        return saved;
    }

    @Override
    @CacheEvict(value = "rooms", key = "#id")
    public Room updateStatus(Long id, RoomStatus status) {
        Room room = findById(id);
        room.setStatus(status);
        Room saved = roomRepository.save(room);
        log.info("Room {} status changed to {}", id, status);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Room findById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Room> findAllRoom(Pageable pageable) {
        return roomRepository.findAll(pageable);
    }

    @Override
    @CacheEvict(value = "rooms", key = "#id")
    public void deleteById(Long id) {
        Room room = findById(id);

        // Delete dependents that don't cascade properly
        favoriteRepository.deleteByRoom_RoomId(id);
        reviewRepository.deleteByRoom_RoomId(id);

        // Must delete bookings via JPA to trigger cascades (Payment, Conversation, etc.)
        List<Booking> bookings = bookingRepository.findByRoom_RoomId(id);
        if (!bookings.isEmpty()) {
            bookingRepository.deleteAll(bookings);
        }

        room.getBookings().clear();
        room.getReviews().clear();

        roomRepository.delete(room);
        log.info("Room with ID {} successfully deleted", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RoomCardResponse> searchRooms(String keyword, Pageable pageable) {
        Pageable safePageable = buildSafePageable(pageable);
        Specification<Room> spec = RoomSpecifications.searchAllCasesDynamic(keyword);

        return roomRepository.findAll(spec, safePageable)
                .map(this::toRoomCardResponse);
    }

    // ==================== Private Helpers ====================

    private List<Amenity> resolveAmenities(List<Long> amenityIds) {
        if (amenityIds == null || amenityIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> requestedIds = amenityIds.stream()
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();

        List<Amenity> amenities = amenityRepository.findAllById(requestedIds);

        Set<Long> foundIds = amenities.stream()
                .map(Amenity::getAmenityId)
                .collect(Collectors.toSet());

        List<Long> missingIds = requestedIds.stream()
                .filter(id -> !foundIds.contains(id))
                .toList();

        if (!missingIds.isEmpty()) {
            throw new ResourceNotFoundException("Amenities not found with IDs: " + missingIds);
        }

        return new ArrayList<>(amenities);
    }

    private Pageable buildSafePageable(Pageable pageable) {
        Sort.Order order = pageable.getSort().stream().findFirst().orElse(null);

        Sort sort = Sort.by(Sort.Direction.DESC, "roomId"); // default

        if (order != null && ALLOWED_SORT_FIELDS.contains(order.getProperty().trim())) {
            String property = order.getProperty().trim();
            Sort.Order safeOrder = new Sort.Order(order.getDirection(), property);

            if (Set.of("title", "location", "roomType").contains(property)) {
                safeOrder = safeOrder.ignoreCase();
            }
            sort = Sort.by(safeOrder);
        }

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }

    private RoomCardResponse toRoomCardResponse(Room room) {
        String primaryPhotoUrl = room.getPhotos().stream()
                .filter(Photo::getIsPrimary)
                .map(Photo::getPhotoUrl)
                .findFirst()
                .orElse(null);

        return new RoomCardResponse(
                room.getRoomId(),
                room.getTitle(),
                room.getLocation(),
                room.getPricePerNight(),
                room.getRoomType(),
                room.getMaxOccupancy(),
                room.getHasPrivateBathroom(),
                room.getIsFurnished(),
                room.getAverageRating(),
                primaryPhotoUrl
        );
    }
}