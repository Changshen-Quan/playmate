package com.playmate.mappers;

import com.playmate.dto.RegistrationDto;
import com.playmate.model.EventRegistration;
import org.springframework.stereotype.Component;

@Component
public class RegistrationMapper {
    public RegistrationDto toDto(EventRegistration eventRegistration) {
        return new RegistrationDto(
                eventRegistration.getId(),
                eventRegistration.getEvent().getId(),
                eventRegistration.getEvent().getTitle(),
                eventRegistration.getRegistrationStatus(),
                eventRegistration.getRegisteredAt()
        );
    }
}
