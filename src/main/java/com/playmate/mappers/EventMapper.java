package com.playmate.mappers;

import com.playmate.dto.EventDto;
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
                event.getCapacity()
        );
    }
}