package com.playmate.repositories;

import com.playmate.model.Event;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

@NullMarked
public interface EventRepository extends JpaRepository<Event, Long>,
        JpaSpecificationExecutor<Event> {

    @Override
    @EntityGraph(attributePaths = "creator")
    Optional<Event> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "creator")
    Page<Event> findAll(Specification<Event> spec, Pageable pageable);
}
