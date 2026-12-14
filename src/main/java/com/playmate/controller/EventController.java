package com.playmate.controller;

import com.playmate.dto.EventDto;
import com.playmate.dto.CreateEventRequest;
import com.playmate.dto.PatchEventRequest;
import com.playmate.dto.UpdateEventRequest;
import com.playmate.model.Event;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final List<Event> list = new ArrayList<>();
    private long nextId = 3;

    public EventController() {
        list.add(new Event(1, "Basketball", "SPORTS", "SBU Gym", 10));
        list.add(new Event(2, "CS study group", "STUDY", "Melville Library", 8));
    }

    @GetMapping
    public List<EventDto> getEvents(@RequestParam(required = false) String title) {
        ArrayList<Event> result = new ArrayList<>();

        for (Event event: list) {
            if (title == null || event.getTitle().equals(title)) {
                result.add(event);
            }
        }

        return result.stream().map(Event -> new EventDto(Event.getId(), Event.getTitle(),
                Event.getCategory(), Event.getLocation(), Event.getCapacity())).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDto> getEventById(@PathVariable(name = "id") long id) {
        for (Event event: list) {
            if (event.getId() == id) {
                return ResponseEntity.ok(new EventDto(event.getId(), event.getTitle(),
                        event.getCategory(), event.getLocation(), event.getCapacity()));
            }
        }

        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<EventDto> createEvent(@Valid @RequestBody CreateEventRequest eventRequest) {
        Event event = new Event(nextId++, eventRequest.title(), eventRequest.category(),
                eventRequest.location(), eventRequest.capacity());
        list.add(event);

        EventDto eventDto = new EventDto(event.getId(), event.getTitle(),
                event.getCategory(), event.getLocation(), event.getCapacity());

        return ResponseEntity.status(HttpStatus.CREATED).body(eventDto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventDto> updateEvent(
            @PathVariable(name = "id") long id,
            @Valid @RequestBody UpdateEventRequest updateEventRequest) {
        for (Event event: list) {
            if (event.getId() == id) {
                event.setTitle(updateEventRequest.title());
                event.setCategory(updateEventRequest.category());
                event.setLocation(updateEventRequest.location());
                event.setCapacity(updateEventRequest.capacity());

                EventDto eventDto = new EventDto(event.getId(), event.getTitle(),
                        event.getCategory(), event.getLocation(), event.getCapacity());

                return ResponseEntity.ok(eventDto);
            }
        }

        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable(name = "id") long id) {
        boolean removed = list.removeIf(event -> event.getId() == id);

        if (removed) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> patchEvent(
            @PathVariable(name = "id") long id,
            @RequestBody PatchEventRequest patchEventRequest) {
        for (Event event: list) {
            if (event.getId() == id) {
                if (patchEventRequest.title() != null) {
                    event.setTitle(patchEventRequest.title());
                }

                if (patchEventRequest.category() != null) {
                    event.setCategory(patchEventRequest.category());
                }

                if (patchEventRequest.location() != null) {
                    event.setLocation(patchEventRequest.location());
                }

                if (patchEventRequest.capacity() != null) {
                    event.setCapacity(patchEventRequest.capacity());
                }

                return ResponseEntity.noContent().build();
            }
        }

        return ResponseEntity.notFound().build();
    }
}
