package org.roomrental.group.RoomieHub.photos;

import java.util.List;

public interface PhotoService {

    Photo create(Photo photo, Long roomId);

    Photo update(Photo photo, Long id);

    Photo findById(Long id);

    List<Photo> findByRoomId(Long roomId);

    void deleteById(Long id);
}