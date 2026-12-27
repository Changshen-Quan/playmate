package com.playmate.repositories;

import com.playmate.model.Event;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

@NullMarked
public interface EventRepository extends JpaRepository<Event, Long> {

    @Override
    @EntityGraph(attributePaths = "creator")
    List<Event> findAll();

    @EntityGraph(attributePaths = "creator")
    List<Event> findByTitle(String title);

    @Override
    @EntityGraph(attributePaths = "creator")
    Optional<Event> findById(Long id);
}
