package org.roomrental.group.RoomieHub.room;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/room")
public class RoomController {

    private final RoomService roomService;
    private final RoomMapper roomMapper;

    public RoomController(RoomService roomService, RoomMapper roomMapper) {
        this.roomService = roomService;
        this.roomMapper = roomMapper;
    }

    // CREATE
    @PostMapping
    @Transactional
    public ResponseEntity<RoomResponseDTO> create(@RequestBody RoomRequestDTO requestDTO) {
        Room entity = roomMapper.toEntity(requestDTO);
        Room room = roomService.create(
                entity,
                requestDTO.ownerId(),
                requestDTO.amenityIds()
        );
        RoomResponseDTO dto = roomMapper.toDTO(room);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @PatchMapping("/{id}/status")
    @Transactional
    public ResponseEntity<RoomResponseDTO> updateStatus(@PathVariable Long id,
                                                  @RequestBody Map<String, String> body) {
        RoomStatus status = RoomStatus.valueOf(body.get("status").toUpperCase());
        Room updated = roomService.updateStatus(id, status);
        return ResponseEntity.ok(roomMapper.toDTO(updated));
    }

    // UPDATE
    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<RoomResponseDTO> update(@PathVariable Long id,
                                                  @RequestBody RoomRequestDTO requestDTO) {
        Room entity = roomMapper.toEntity(requestDTO);
        Room room = roomService.update(id, entity);
        RoomResponseDTO dto = roomMapper.toDTO(room);
        return ResponseEntity.ok(dto);
    }

    // GET BY ID
    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<RoomResponseDTO> findById(@PathVariable Long id) {
        Room room = roomService.findById(id);
        RoomResponseDTO dto = roomMapper.toDTO(room);
        return ResponseEntity.ok(dto);
    }

    // GET ALL WITH PAGINATION
    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<Page<RoomResponseDTO>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Room> rooms = roomService.findAllRoom(pageable);
        Page<RoomResponseDTO> dtoPage = rooms.map(roomMapper::toDTO);
        return ResponseEntity.ok(dtoPage);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        roomService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<Page<RoomCardResponse>> searchRooms(
            @RequestParam(required = false) String keyword,
            @PageableDefault(
                    size = 12,
                    sort = "roomId",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return ResponseEntity.ok(
                roomService.searchRooms(keyword, pageable)
        );
    }

}