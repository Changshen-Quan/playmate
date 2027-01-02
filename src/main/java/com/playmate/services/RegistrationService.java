package com.playmate.services;

import com.playmate.dto.RegistrationDto;
import com.playmate.exceptions.DuplicateRegistrationException;
import com.playmate.exceptions.EventNotFoundException;
import com.playmate.exceptions.RegistrationNotFoundException;
import com.playmate.exceptions.UserNotFoundException;
import com.playmate.mappers.RegistrationMapper;
import com.playmate.model.Event;
import com.playmate.model.EventRegistration;
import com.playmate.model.RegistrationStatus;
import com.playmate.model.User;
import com.playmate.repositories.EventRegistrationRepository;
import com.playmate.repositories.EventRepository;
import com.playmate.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional
public class RegistrationService {
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final EventRegistrationRepository eventRegistrationRepository;
    private final RegistrationMapper registrationMapper;

    public RegistrationDto registerEvent(String email, long eventId) {
        User user = userRepository.findByEmail(email).orElseThrow(
                () -> new UserNotFoundException("User not found."));

        Event event = eventRepository.findById(eventId).orElseThrow(
                () -> new EventNotFoundException("Event not found."));

        EventRegistration existingRegistration = eventRegistrationRepository
                .findByUserIdAndEventId(user.getId(), eventId)
                .orElse(null);

        if (existingRegistration != null &&
                existingRegistration.getRegistrationStatus() != RegistrationStatus.CANCELLED) {
            throw new DuplicateRegistrationException(
                    "You have already registered for this event.");
        }

        long confirmedCount = eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        eventId, RegistrationStatus.CONFIRMED);

        RegistrationStatus status = RegistrationStatus.CONFIRMED;

        if (confirmedCount >= event.getCapacity()) {
            status = RegistrationStatus.WAITLISTED;
        }


        Instant now = Instant.now();

        EventRegistration eventRegistration;

        if (existingRegistration != null) {
            existingRegistration.setRegistrationStatus(status);
            existingRegistration.setRegisteredAt(now);
            eventRegistration = existingRegistration;
        } else {
            eventRegistration = EventRegistration.builder()
                    .user(user)
                    .event(event)
                    .registrationStatus(status)
                    .registeredAt(now)
                    .build();

            eventRegistration = eventRegistrationRepository.save(eventRegistration);
        }

        return registrationMapper.toDto(eventRegistration);
    }

    public void cancelRegistration(String email, long eventId) {
        User user = userRepository.findByEmail(email).orElseThrow(
                () -> new UserNotFoundException("User not found."));

        EventRegistration eventRegistration = eventRegistrationRepository
                .findByUserIdAndEventId(user.getId(), eventId)
                .orElseThrow(
                        () -> new RegistrationNotFoundException("Active registration not found."));

        if (eventRegistration.getRegistrationStatus() == RegistrationStatus.CANCELLED) {
            throw new RegistrationNotFoundException("Active registration not found.");
        }

        if (eventRegistration.getRegistrationStatus() == RegistrationStatus.WAITLISTED) {
            eventRegistration.setRegistrationStatus(RegistrationStatus.CANCELLED);
            return;
        }

        eventRegistration.setRegistrationStatus(RegistrationStatus.CANCELLED);

        EventRegistration first = eventRegistrationRepository
                .findFirstByEventIdAndRegistrationStatusOrderByRegisteredAtAscUserIdAsc(
                        eventId, RegistrationStatus.WAITLISTED).orElse(null);

        if (first == null) {
            return;
        }

        first.setRegistrationStatus(RegistrationStatus.CONFIRMED);
    }
}
