package com.playmate.services;

import com.playmate.dto.CreateEventRequest;
import com.playmate.dto.EventDto;
import com.playmate.dto.PatchEventRequest;
import com.playmate.dto.UpdateEventRequest;
import com.playmate.exceptions.InvalidSortException;
import com.playmate.mappers.EventMapper;
import com.playmate.model.Event;
import com.playmate.repositories.EventRepository;
import com.playmate.repositories.UserRepository;
import com.playmate.repositories.specifications.EventSpec;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventMapper eventMapper;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<EventDto> getEvents(String title,
                                    String category,
                                    String location,
                                    Integer minCapacity,
                                    Pageable pageable) {
        Sort sort = pageable.getSort();

        validateSort(sort);

        sort = normalizeSort(sort);

        pageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                sort
        );

        Specification<Event> spec = Specification.unrestricted();

        if (title != null) {
            spec = spec.and(EventSpec.byTitle(title));
        }

        if (category != null) {
            spec = spec.and(EventSpec.byCategory(category));
        }

        if (location != null) {
            spec = spec.and(EventSpec.byLocation(location));
        }

        if (minCapacity != null) {
            spec = spec.and(EventSpec.hasCapacityGreaterThanOrEqualTo(minCapacity));
        }

        return eventRepository.findAll(spec, pageable)
                .map(eventMapper::toDto);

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
    }

    private void validateSort(Sort sort) {
        Set<String> allowedFields = Set.of("capacity", "id");

        for (Sort.Order order : sort) {
            if (!allowedFields.contains(order.getProperty())) {
                throw new InvalidSortException(
                        "Invalid sort field: " + order.getProperty()
                );
            }
        }
    }

    private Sort normalizeSort(Sort sort) {
        if (sort.isUnsorted()) {
            return Sort.by("id").descending();
        }

        if (sort.getOrderFor("id") == null) {
            return sort.and(Sort.by("id").descending());
        }

        return sort;
    }
}