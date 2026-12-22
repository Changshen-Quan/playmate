package com.playmate.services;

import com.playmate.dto.CreateEventRequest;
import com.playmate.dto.EventDto;
import com.playmate.dto.PatchEventRequest;
import com.playmate.dto.UpdateEventRequest;
import com.playmate.mappers.EventMapper;
import com.playmate.model.Event;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EventService {

    private final EventMapper eventMapper;
    private final List<Event> list = new ArrayList<>();
    private long nextId = 3;

    public EventService(EventMapper eventMapper) {
        this.eventMapper = eventMapper;

        list.add(new Event(1L, "Basketball", "SPORTS", "SBU Gym", 10));
        list.add(new Event(2L, "CS study group", "STUDY", "Melville Library", 8));
    }

    public List<EventDto> getEvents(String title) {
        ArrayList<Event> result = new ArrayList<>();

        for (Event event : list) {
            if (title == null || event.getTitle().equals(title)) {
                result.add(event);
            }
        }

        return result.stream()
                .map(eventMapper::toDto)
                .toList();
    }

    public EventDto getEventById(long id) {
        for (Event event : list) {
            if (event.getId() == id) {
                return eventMapper.toDto(event);
            }
        }

        return null;
    }

    public EventDto createEvent(CreateEventRequest createEventRequest) {
        Event event = new Event(
                nextId++,
                createEventRequest.title(),
                createEventRequest.category(),
                createEventRequest.location(),
                createEventRequest.capacity()
        );

        list.add(event);

        return eventMapper.toDto(event);
    }

    public EventDto updateEvent(long id, UpdateEventRequest updateEventRequest) {
        for (Event event : list) {
            if (event.getId() == id) {
                event.setTitle(updateEventRequest.title());
                event.setCategory(updateEventRequest.category());
                event.setLocation(updateEventRequest.location());
                event.setCapacity(updateEventRequest.capacity());

                return eventMapper.toDto(event);
            }
        }

        return null;
    }

    public boolean deleteEvent(long id) {
        return list.removeIf(event -> event.getId() == id);
    }

    public boolean patchEvent(long id, PatchEventRequest patchEventRequest) {
        for (Event event : list) {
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

                return true;
            }
        }

        return false;
    }
}