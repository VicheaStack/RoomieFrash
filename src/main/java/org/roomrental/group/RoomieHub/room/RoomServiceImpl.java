package org.roomrental.group.RoomieHub.room;

import lombok.extern.slf4j.Slf4j;
import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;
import org.roomrental.group.RoomieHub.user.User;
import org.roomrental.group.RoomieHub.user.UserRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Service
@Slf4j
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    public RoomServiceImpl(RoomRepository roomRepository, UserRepository userRepository) {
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
    }

    @CacheEvict(value = "rooms", allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Room create(Room room, Long ownerId) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with id: " + ownerId));

        room.setOwner(owner);

        if (roomRepository.existsByOwnerAndTitle(owner, room.getTitle())) {
            throw new IllegalArgumentException("Room already exists with this title for owner: " + room.getTitle());
        }

        Room saved = roomRepository.save(room);
        log.info("Room created: {}", saved);
        return saved;
    }

    @CacheEvict(value = "rooms", key = "#id")
    @Transactional
    @Override
    public Room update(Long id, Room room) {
        Room check = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + id));

        check.setTitle(room.getTitle());
        check.setDescription(room.getDescription());
        check.setPricePerNight(room.getPricePerNight());
        check.setLocation(room.getLocation());
        check.setSizeSqft(room.getSizeSqft());
        check.setMaxOccupancy(room.getMaxOccupancy());
        check.setHasPrivateBathroom(room.getHasPrivateBathroom());
        check.setIsFurnished(room.getIsFurnished());
        check.setIsVerified(room.getIsVerified());

        Room save = roomRepository.save(check);
        log.info("Room updated: {}", save);
        return save;
    }

    @Cacheable(value = "rooms", key = "#id")
    @Transactional(readOnly = true)
    @Override
    public Room findById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found! " + id));
    }

    @Transactional(readOnly = true)
    @Override
    public Page<Room> findAllRoom(Pageable pageable) {
        log.info("Fetching all rooms by page: {}, {}", pageable.getPageNumber(), pageable.getPageSize());
        return roomRepository.findAll(pageable);
    }

    @CacheEvict(value = "rooms", key = "#id")
    @Transactional
    @Override
    public void deleteById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));

        roomRepository.delete(room);
        log.info("Room with ID: {} successfully deleted", id);
    }
}