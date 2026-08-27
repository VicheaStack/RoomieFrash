package org.roomrental.group.RoomieHub.photos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PhotoRepository extends JpaRepository<Photo, Long> {
    List<Photo> findByRoom_RoomIdOrderByDisplayOrderAsc(Long roomId);

    @Query("SELECT p FROM Photo p WHERE p.room.roomId = :roomId")
    List<Photo> findByRoomId(Long roomId);
    void deleteByRoom_RoomId(Long roomId);
}
