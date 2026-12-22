package com.playmate.services;

import com.playmate.dto.CreateEventRequest;
import com.playmate.dto.EventDto;
import com.playmate.dto.PatchEventRequest;
import com.playmate.dto.UpdateEventRequest;
import com.playmate.mappers.EventMapper;
import com.playmate.model.Event;
import com.playmate.repositories.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventMapper eventMapper;
    private final EventRepository eventRepository;

    public List<EventDto> getEvents(String title) {
        List<Event> events;

        if (title == null) {
            events = eventRepository.findAll();
        } else {
            events = eventRepository.findByTitle(title);
        }

        return events.stream()
                .map(eventMapper::toDto)
                .toList();
    }

    public EventDto getEventById(long id) {
        Event event = eventRepository.findById(id).orElse(null);

        if (event == null) {
            return null;
        }

        return eventMapper.toDto(event);
    }

    public EventDto createEvent(CreateEventRequest createEventRequest) {
        Event event = eventMapper.toEntity(createEventRequest);

        event = eventRepository.save(event);

        return eventMapper.toDto(event);
    }

    @Transactional
    public EventDto updateEvent(long id, UpdateEventRequest updateEventRequest) {
        Event event = eventRepository.findById(id).orElse(null);

        if (event == null) {
            return null;
        }

        eventMapper.updateEntity(event, updateEventRequest);

        return eventMapper.toDto(event);
    }

    public boolean deleteEvent(long id) {
        Event event = eventRepository.findById(id).orElse(null);

        if (event == null) {
            return false;
        }

        eventRepository.delete(event);

        return true;
    }

    @Transactional
    public boolean patchEvent(long id, PatchEventRequest patchEventRequest) {
        Event event = eventRepository.findById(id).orElse(null);

        if (event == null) {
            return false;
        }

        eventMapper.patchEntity(event, patchEventRequest);

        return true;
    }
}