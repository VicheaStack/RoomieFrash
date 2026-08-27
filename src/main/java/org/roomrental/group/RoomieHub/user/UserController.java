package org.roomrental.group.RoomieHub.user;

import org.apache.coyote.Response;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService,
                          UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @PostMapping("/admin")
    public ResponseEntity<UserResponseDTO> createAdmin(
            @RequestBody UserRequestDTO userRequestDTO) {

        User entity = userMapper.toEntity(userRequestDTO);
        User created = userService.create(entity, UserRole.ADMIN);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userMapper.toDTO(created));
    }

    @PostMapping("/owner")
    public ResponseEntity<UserResponseDTO> createOwner(
            @RequestBody UserRequestDTO userRequestDTO) {

        User entity = userMapper.toEntity(userRequestDTO);
        User created = userService.create(entity, UserRole.OWNER);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userMapper.toDTO(created));
    }

    @PostMapping("/tenant")
    public ResponseEntity<UserResponseDTO> createTenant(
            @RequestBody UserRequestDTO userRequestDTO) {

        User entity = userMapper.toEntity(userRequestDTO);
        User created = userService.create(entity, UserRole.RENTER);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userMapper.toDTO(created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> findById(
            @PathVariable Long id) {

        User user = userService.findById(id);

        return ResponseEntity.ok(userMapper.toDTO(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(
            @PathVariable Long id,
            @RequestBody UserRequestDTO userRequestDTO) {

        User entity = userMapper.toEntity(userRequestDTO);
        User updated = userService.updateUser(id, entity);

        return ResponseEntity.ok(userMapper.toDTO(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(
            @PathVariable Long id) {

        userService.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Page<UserResponseDTO>> findAllUser(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<User> all = userService.findAll(pageable);
        Page<UserResponseDTO> response = all.map(userMapper::toDTO);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/active-status")
    public ResponseEntity<UserResponseDTO> updateActiveStatus(@PathVariable Long id,
                                                              @RequestParam boolean isActive){
        User user = userService.updateActiveStatus(id, isActive);
        UserResponseDTO dto = userMapper.toDTO(user);
        return ResponseEntity.ok(dto);
    }
}