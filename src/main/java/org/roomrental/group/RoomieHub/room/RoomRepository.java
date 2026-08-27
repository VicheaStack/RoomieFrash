package org.roomrental.group.RoomieHub.room;

import org.roomrental.group.RoomieHub.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long>, JpaSpecificationExecutor<Room> {

    boolean existsByOwnerAndTitle(User owner, String title);

    @EntityGraph(attributePaths = {"amenities"})
    List<Room> findAll();


    @EntityGraph(attributePaths = {"photos"})
    Page<Room> findAll(Specification<Room> spec, Pageable pageable);
}