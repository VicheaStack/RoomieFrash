package org.roomrental.group.RoomieHub.room;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RoomService {

    Room create(Room room, Long ownerId, List<Long> amenityIds);

    Room update(Long id, Room room);

    Room findById(Long id);

    Page<Room> findAllRoom(Pageable pageable);

    void deleteById(Long id);

    Room updateStatus(Long id, RoomStatus status);

    Page<RoomCardResponse> searchRooms(
            String keyword,
            Pageable pageable
    );
}