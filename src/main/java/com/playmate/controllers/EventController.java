package com.playmate.controllers;

import com.playmate.dto.*;
import com.playmate.services.EventService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @GetMapping
    public PageResponse<EventDto> getEvents(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) @Positive Integer minCapacity,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            Sort sort
    ) {
        Pageable pageable = PageRequest.of(page, size, sort);

        return PageResponse.toPageResponse(eventService.getEvents(
                title, category, location, minCapacity, pageable)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDto> getEventById(@PathVariable(name = "id") long id) {
        EventDto eventDto = eventService.getEventById(id);

        if (eventDto != null) {
            return ResponseEntity.ok(eventDto);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<EventDto> createEvent(
            @Valid @RequestBody CreateEventRequest createEventRequest,
            Authentication authentication) {
        String email = authentication.getName();

        return ResponseEntity.status(HttpStatus.CREATED).
                body(eventService.createEvent(createEventRequest, email));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventDto> updateEvent(
            @PathVariable(name = "id") long id,
            @Valid @RequestBody UpdateEventRequest updateEventRequest,
            Authentication authentication) {

        EventDto eventDto = eventService.updateEvent(id, updateEventRequest,
                authentication.getName());

        if (eventDto != null) {
            return ResponseEntity.ok(eventDto);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable(name = "id") long id,
                                            Authentication authentication) {
        boolean removed = eventService.deleteEvent(id, authentication.getName());

        if (removed) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> patchEvent(
            @PathVariable(name = "id") long id,
            @Valid @RequestBody PatchEventRequest patchEventRequest,
            Authentication authentication) {
        boolean patched = eventService.patchEvent(id, patchEventRequest,
                authentication.getName());

        if (patched) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
