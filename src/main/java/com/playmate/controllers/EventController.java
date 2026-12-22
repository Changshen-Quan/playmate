package com.playmate.controllers;

import com.playmate.dto.EventDto;
import com.playmate.dto.CreateEventRequest;
import com.playmate.dto.PatchEventRequest;
import com.playmate.dto.UpdateEventRequest;
import com.playmate.services.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @GetMapping
    public List<EventDto> getEvents(@RequestParam(required = false) String title) {
        return eventService.getEvents(title);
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
            @Valid @RequestBody CreateEventRequest createEventRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).
                body(eventService.createEvent(createEventRequest));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventDto> updateEvent(
            @PathVariable(name = "id") long id,
            @Valid @RequestBody UpdateEventRequest updateEventRequest) {

        EventDto eventDto = eventService.updateEvent(id, updateEventRequest);

        if (eventDto != null) {
            return ResponseEntity.ok(eventDto);
        } else {
            return ResponseEntity.notFound().build();
        }


    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable(name = "id") long id) {
        boolean removed = eventService.deleteEvent(id);

        if (removed) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> patchEvent(
            @PathVariable(name = "id") long id,
            @Valid @RequestBody PatchEventRequest patchEventRequest) {
        boolean patched = eventService.patchEvent(id, patchEventRequest);

        if (patched) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
