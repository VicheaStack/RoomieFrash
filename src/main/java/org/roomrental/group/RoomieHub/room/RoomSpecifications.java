package org.roomrental.group.RoomieHub.room;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class RoomSpecifications {

    public static Specification<Room> searchAllCasesDynamic(String keyword) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Only available rooms
            predicates.add(cb.equal(root.get("status"), RoomStatus.AVAILABLE));

            if (keyword == null || keyword.isBlank()) {
                return cb.and(predicates.toArray(new Predicate[0]));
            }

            String cleanKeyword = keyword.trim();
            String lowerKeyword = cleanKeyword.toLowerCase();
            String pattern = "%" + lowerKeyword + "%";
            List<Predicate> searchPredicates = new ArrayList<>();

            // Case-insensitive partial text search
            searchPredicates.add(cb.like(cb.lower(root.get("location")), pattern));
            searchPredicates.add(cb.like(cb.lower(root.get("title")), pattern));
            searchPredicates.add(cb.like(cb.lower(root.get("roomType")), pattern));

            // Numeric search
            try {
                Double value = Double.parseDouble(cleanKeyword);
                searchPredicates.add(cb.equal(root.get("pricePerNight"), value));
                searchPredicates.add(cb.equal(root.get("maxOccupancy"), value.intValue()));
                searchPredicates.add(cb.equal(root.get("sizeSqft"), value.intValue()));
            } catch (NumberFormatException ignored) {}

            // Boolean search
            if ("true".equalsIgnoreCase(cleanKeyword) || "false".equalsIgnoreCase(cleanKeyword)) {
                Boolean value = Boolean.parseBoolean(cleanKeyword);
                searchPredicates.add(cb.equal(root.get("hasPrivateBathroom"), value));
                searchPredicates.add(cb.equal(root.get("isFurnished"), value));
                searchPredicates.add(cb.equal(root.get("isVerified"), value));
            }

            predicates.add(cb.or(searchPredicates.toArray(new Predicate[0])));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}