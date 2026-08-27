package org.roomrental.group.RoomieHub.photos;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;
import org.roomrental.group.RoomieHub.room.Room;
import org.roomrental.group.RoomieHub.room.RoomRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PhotoServiceImpl implements PhotoService {

    private final PhotoRepository photoRepository;
    private final RoomRepository roomRepository;

    @CacheEvict(
            value = "photo.id",
            key = "#result.photoId",
            condition = "#result != null"
    )
    @Override
    public Photo create(
            Photo photo,
            Long roomId
    ) {

        Room room = roomRepository
                .findById(roomId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Room not found with id: " + roomId
                        )
                );

        photo.setRoom(room);

        Photo saved = photoRepository.save(photo);

        log.info(
                "Photo created with id: {} for room: {}",
                saved.getPhotoId(),
                roomId
        );

        return saved;
    }

    @CacheEvict(
            value = "photo.id",
            key = "#id"
    )
    @Override
    public Photo update(
            Photo photo,
            Long id
    ) {

        Photo existing = photoRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Photo not found with id: " + id
                        )
                );

        if (photo.getPhotoUrl() != null) {
            existing.setPhotoUrl(
                    photo.getPhotoUrl()
            );
        }

        if (photo.getCaption() != null) {
            existing.setCaption(
                    photo.getCaption()
            );
        }

        if (photo.getIsPrimary() != null) {
            existing.setIsPrimary(
                    photo.getIsPrimary()
            );
        }

        if (photo.getDisplayOrder() != null) {
            existing.setDisplayOrder(
                    photo.getDisplayOrder()
            );
        }

        Photo updated =
                photoRepository.save(existing);

        log.info(
                "Photo updated with id: {}",
                updated.getPhotoId()
        );

        return updated;
    }

    @Cacheable(
            value = "photo.id",
            key = "#id"
    )
    @Transactional(readOnly = true)
    @Override
    public Photo findById(Long id) {

        return photoRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Photo not found with id: " + id
                        )
                );
    }

    @Transactional(readOnly = true)
    @Override
    public List<Photo> findByRoomId(Long roomId) {

        return photoRepository
                .findByRoom_RoomIdOrderByDisplayOrderAsc(
                        roomId
                );
    }

    @CacheEvict(
            value = "photo.id",
            key = "#id"
    )
    @Override
    public void deleteById(Long id) {

        Photo photo =
                photoRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Photo not found with id: " + id
                                )
                        );

        photoRepository.delete(photo);

        log.info(
                "Photo deleted with id: {}",
                id
        );
    }
}