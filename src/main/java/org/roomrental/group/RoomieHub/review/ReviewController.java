package org.roomrental.group.RoomieHub.review;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewMapper reviewMapper;

    public ReviewController(
            ReviewService reviewService,
            ReviewMapper reviewMapper
    ) {
        this.reviewService = reviewService;
        this.reviewMapper = reviewMapper;
    }

    @PostMapping
    public ResponseEntity<ReviewResponseDTO> create(
            @Valid @RequestBody ReviewRequestDTO requestDTO
    ) {

        Review review = reviewService.create(
                reviewMapper.toEntity(requestDTO),
                requestDTO.renterId(),
                requestDTO.roomId(),
                requestDTO.bookingId()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(reviewMapper.toDTO(review));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReviewResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequestDTO requestDTO
    ) {

        Review review = reviewService.update(
                reviewMapper.toEntity(requestDTO),
                id
        );

        return ResponseEntity.ok(
                reviewMapper.toDTO(review)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponseDTO> findById(
            @PathVariable Long id
    ) {

        Review review = reviewService.findById(id);

        return ResponseEntity.ok(
                reviewMapper.toDTO(review)
        );
    }

    @GetMapping
    public ResponseEntity<Page<ReviewResponseDTO>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        Pageable pageable = PageRequest.of(page, size);

        Page<ReviewResponseDTO> reviews =
                reviewService.findAll(pageable)
                        .map(reviewMapper::toDTO);

        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/room/{roomId}")
    public ResponseEntity<Page<ReviewResponseDTO>> findByRoom(
            @PathVariable Long roomId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        Pageable pageable = PageRequest.of(page, size);

        Page<ReviewResponseDTO> reviews =
                reviewService.findByRoom(
                        roomId,
                        pageable
                ).map(reviewMapper::toDTO);

        return ResponseEntity.ok(reviews);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(
            @PathVariable Long id
    ) {

        reviewService.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/owner-response")
    public ResponseEntity<ReviewResponseDTO> addOwnerResponse(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        String response = body.get("ownerResponse");

        Review review = reviewService.addOwnerResponse(id, response);

        return ResponseEntity.ok(reviewMapper.toDTO(review));
    }
}