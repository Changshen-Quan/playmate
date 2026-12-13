package com.playmate.controller;

import com.playmate.dto.EventDto;
import com.playmate.dto.EventRequest;
import com.playmate.model.Event;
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
    public ResponseEntity<EventDto> getEventById(@PathVariable long id) {
        for (Event event: list) {
            if (event.getId() == id) {
                return ResponseEntity.ok(new EventDto(event.getId(), event.getTitle(),
                        event.getCategory(), event.getLocation(), event.getCapacity()));
            }
        }

        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<EventDto> createEvent(@RequestBody EventRequest eventRequest) {
        Event event = new Event(nextId++, eventRequest.title(), eventRequest.category(),
                eventRequest.location(), eventRequest.capacity());
        list.add(event);

        EventDto eventDto = new EventDto(event.getId(), event.getTitle(),
                event.getCategory(), event.getLocation(), event.getCapacity());

        return ResponseEntity.status(HttpStatus.CREATED).body(eventDto);
    }


}
