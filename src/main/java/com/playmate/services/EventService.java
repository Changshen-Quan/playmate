package com.playmate.services;

import com.playmate.dto.CreateEventRequest;
import com.playmate.dto.EventDto;
import com.playmate.dto.PatchEventRequest;
import com.playmate.dto.UpdateEventRequest;
import com.playmate.mappers.EventMapper;
import com.playmate.model.Event;
import com.playmate.repositories.EventRepository;
import com.playmate.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventMapper eventMapper;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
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

    @Transactional(readOnly = true)
    public EventDto getEventById(long id) {
        Event event = eventRepository.findById(id).orElse(null);

        if (event == null) {
            return null;
        }

        return eventMapper.toDto(event);
    }

    @Transactional
    public EventDto createEvent(CreateEventRequest createEventRequest,
                                String email) {

        var user = userRepository.findByEmail(email).orElseThrow();

        Event event = eventMapper.toEntity(createEventRequest);

        event.setCreator(user);

        event = eventRepository.save(event);

        return eventMapper.toDto(event);
    }

    @Transactional
    public EventDto updateEvent(long id,
                                UpdateEventRequest updateEventRequest,
                                String authenticatedEmail) {
        Event event = eventRepository.findById(id).orElse(null);

        if (event == null) {
            return null;
        }

        validateOwnership(event, authenticatedEmail);

        eventMapper.updateEntity(event, updateEventRequest);

        return eventMapper.toDto(event);
    }

    @Transactional
    public boolean patchEvent(long id,
                              PatchEventRequest patchEventRequest,
                              String authenticatedEmail) {
        Event event = eventRepository.findById(id).orElse(null);

        if (event == null) {
            return false;
        }

        validateOwnership(event, authenticatedEmail);

        eventMapper.patchEntity(event, patchEventRequest);

        return true;
    }

    @Transactional
    public boolean deleteEvent(long id, String authenticatedEmail) {
        Event event = eventRepository.findById(id).orElse(null);

        if (event == null) {
            return false;
        }

        validateOwnership(event, authenticatedEmail);

        eventRepository.delete(event);

        return true;
    }

    private void validateOwnership(Event event, String authenticatedEmail) {
        String email = event.getCreator().getEmail();

        if (!email.equals(authenticatedEmail)) {
            throw new AccessDeniedException(
                    "Only the event creator can modify or delete this event."
            );
        }
    }}