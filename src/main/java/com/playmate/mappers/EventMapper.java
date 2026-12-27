package com.playmate.mappers;

import com.playmate.dto.CreateEventRequest;
import com.playmate.dto.EventDto;
import com.playmate.dto.PatchEventRequest;
import com.playmate.dto.UpdateEventRequest;
import com.playmate.model.Event;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public EventDto toDto(Event event) {
        return new EventDto(
                event.getId(),
                event.getTitle(),
                event.getCategory(),
                event.getLocation(),
                event.getCapacity(),
                event.getCreator().getId(),
                event.getCreator().getName()
        );
    }

    public Event toEntity(CreateEventRequest request) {
        Event event = new Event();

        event.setTitle(request.title());
        event.setCategory(request.category());
        event.setLocation(request.location());
        event.setCapacity(request.capacity());

        return event;
    }

    public void updateEntity(Event event, UpdateEventRequest request) {
        event.setTitle(request.title());
        event.setCategory(request.category());
        event.setLocation(request.location());
        event.setCapacity(request.capacity());
    }

    public void patchEntity(Event event, PatchEventRequest patchEventRequest) {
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
    }
}