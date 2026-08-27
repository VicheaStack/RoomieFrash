package org.roomrental.group.RoomieHub.review;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.roomrental.group.RoomieHub.booking.Booking;
import org.roomrental.group.RoomieHub.room.Room;
import org.roomrental.group.RoomieHub.user.User;

import java.time.LocalDateTime;

@Entity
@Table(name = "reviews", indexes = {
        @Index(name = "idx_room", columnList = "room_id"),
        @Index(name = "idx_renter", columnList = "renter_id")
})
@Getter
@Setter
@NoArgsConstructor
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reviewId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "renter_id", nullable = false)
    private User renter;

    @OneToOne
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @Min(1)
    @Max(5)
    @Column(nullable = false)
    private Integer rating;

    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String comment;

    @Column(columnDefinition = "TEXT")
    private String ownerResponse;

    private Boolean isVerified = false;

    private Boolean isFlagged = false;

    private String flagReason;

    private Integer helpfulCount = 0;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // FIX: Builder placed cleanly on an All-Args constructor to handle default values safely
    @Builder
    public Review(Long reviewId, Room room, User renter, Booking booking, Integer rating,
                  String title, String comment, String ownerResponse, Boolean isVerified,
                  Boolean isFlagged, String flagReason, Integer helpfulCount,
                  LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.reviewId = reviewId;
        this.room = room;
        this.renter = renter;
        this.booking = booking;
        this.rating = rating;
        this.title = title;
        this.comment = comment;
        this.ownerResponse = ownerResponse;
        this.isVerified = isVerified != null ? isVerified : false;
        this.isFlagged = isFlagged != null ? isFlagged : false;
        this.flagReason = flagReason;
        this.helpfulCount = helpfulCount != null ? helpfulCount : 0;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
