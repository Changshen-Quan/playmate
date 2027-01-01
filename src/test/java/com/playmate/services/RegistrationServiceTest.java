package com.playmate.services;

import com.playmate.dto.RegistrationDto;
import com.playmate.exceptions.DuplicateRegistrationException;
import com.playmate.exceptions.EventNotFoundException;
import com.playmate.exceptions.UserNotFoundException;
import com.playmate.model.*;
import com.playmate.repositories.EventRegistrationRepository;
import com.playmate.repositories.EventRepository;
import com.playmate.repositories.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class RegistrationServiceTest {
    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private EventRegistrationRepository eventRegistrationRepository;

    @Autowired
    private EntityManager entityManager;

    private User tom;
    private User john;
    private User alex;
    private User jack;
    private Event event;

    @BeforeEach
    void setUp() {
        tom = createUser("Tom", "tom@example.com");
        john = createUser("John", "john@example.com");
        alex = createUser("Alex", "alex@example.com");
        jack = createUser("Jack", "jack@example.com");

        event = createEvent("Basketball", tom);
    }

    @Test
    void registerEventTest() {
        long eventId = event.getId();

        RegistrationDto result = registrationService.registerEvent(
                tom.getEmail(), eventId);

        assertTrue(result.id() > 0);
        assertEquals(eventId, result.eventId());
        assertEquals(RegistrationStatus.CONFIRMED, result.status());
        assertNotNull(result.registeredAt());

        entityManager.flush();
        entityManager.clear();

        EventRegistration registration = eventRegistrationRepository
                .findByUserIdAndEventId(tom.getId(), eventId)
                .orElseThrow();

        assertEquals(result.id(), registration.getId());
        assertEquals(tom.getId(), registration.getUser().getId());
        assertEquals(eventId, registration.getEvent().getId());
        assertEquals(RegistrationStatus.CONFIRMED,
                registration.getRegistrationStatus());
        assertNotNull(registration.getRegisteredAt());
    }

    @Test
    void capacityLimitTest() {
        long eventId = event.getId();

        RegistrationDto tomResult = registrationService.registerEvent(
                tom.getEmail(), eventId);

        RegistrationDto johnResult = registrationService.registerEvent(
                john.getEmail(), eventId);

        RegistrationDto alexResult = registrationService.registerEvent(
                alex.getEmail(), eventId);

        RegistrationDto jackResult = registrationService.registerEvent(
                jack.getEmail(), eventId);

        entityManager.flush();
        entityManager.clear();

        assertEquals(RegistrationStatus.CONFIRMED, tomResult.status());
        assertEquals(RegistrationStatus.CONFIRMED, johnResult.status());
        assertEquals(RegistrationStatus.WAITLISTED, alexResult.status());
        assertEquals(RegistrationStatus.WAITLISTED, jackResult.status());

        entityManager.flush();
        entityManager.clear();

        assertEquals(2L,
                eventRegistrationRepository.countByEventIdAndRegistrationStatus(
                        eventId, RegistrationStatus.CONFIRMED));

        assertEquals(2L,
                eventRegistrationRepository.countByEventIdAndRegistrationStatus(
                        eventId, RegistrationStatus.WAITLISTED));
    }

    @Test
    void duplicateConfirmedTest() {
        long eventId = event.getId();

        RegistrationDto result = registrationService.registerEvent(
                tom.getEmail(), eventId);

        assertEquals(RegistrationStatus.CONFIRMED, result.status());

        assertThrows(DuplicateRegistrationException.class, () -> {
            registrationService.registerEvent(tom.getEmail(), eventId);
        });
    }

    @Test
    void duplicateWaitlistedTest() {
        long eventId = event.getId();

        registrationService.registerEvent(tom.getEmail(), eventId);
        registrationService.registerEvent(john.getEmail(), eventId);

        RegistrationDto alexResult = registrationService.registerEvent(
                alex.getEmail(), eventId);

        assertEquals(RegistrationStatus.WAITLISTED, alexResult.status());

        assertThrows(DuplicateRegistrationException.class, () -> {
            registrationService.registerEvent(alex.getEmail(), eventId);
        });
    }
    @Test
    void reRegisterConfirmedTest() {
        long eventId = event.getId();

        Instant oldTime = Instant.parse("2026-12-29T10:00:00Z");

        EventRegistration oldRegistration = EventRegistration.builder()
                .user(tom)
                .event(event)
                .registrationStatus(RegistrationStatus.CANCELLED)
                .registeredAt(oldTime)
                .build();

        oldRegistration = eventRegistrationRepository.save(oldRegistration);

        long oldId = oldRegistration.getId();

        RegistrationDto result = registrationService.registerEvent(
                tom.getEmail(), eventId);

        assertEquals(RegistrationStatus.CONFIRMED, result.status());
        assertEquals(oldId, result.id());
        assertTrue(result.registeredAt().isAfter(oldTime));

        entityManager.flush();
        entityManager.clear();

        EventRegistration registration = eventRegistrationRepository
                .findByUserIdAndEventId(tom.getId(), eventId)
                .orElseThrow();

        assertEquals(oldId, registration.getId());
        assertEquals(RegistrationStatus.CONFIRMED,
                registration.getRegistrationStatus());
        assertTrue(registration.getRegisteredAt().isAfter(oldTime));
    }

    @Test
    void reRegisterWaitlistedTest() {
        long eventId = event.getId();

        Instant oldTime = Instant.parse("2026-12-29T10:00:00Z");

        EventRegistration oldRegistration = EventRegistration.builder()
                .user(alex)
                .event(event)
                .registrationStatus(RegistrationStatus.CANCELLED)
                .registeredAt(oldTime)
                .build();

        oldRegistration = eventRegistrationRepository.save(oldRegistration);

        long oldId = oldRegistration.getId();

        registrationService.registerEvent(tom.getEmail(), eventId);
        registrationService.registerEvent(john.getEmail(), eventId);

        RegistrationDto result = registrationService.registerEvent(
                alex.getEmail(), eventId);

        assertEquals(RegistrationStatus.WAITLISTED, result.status());
        assertEquals(oldId, result.id());
        assertTrue(result.registeredAt().isAfter(oldTime));

        entityManager.flush();
        entityManager.clear();

        EventRegistration registration = eventRegistrationRepository
                .findByUserIdAndEventId(alex.getId(), eventId)
                .orElseThrow();

        assertEquals(oldId, registration.getId());
        assertEquals(RegistrationStatus.WAITLISTED,
                registration.getRegistrationStatus());
        assertTrue(registration.getRegisteredAt().isAfter(oldTime));

        assertEquals(2L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        eventId, RegistrationStatus.CONFIRMED));

        assertEquals(1L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        eventId, RegistrationStatus.WAITLISTED));
    }

    @Test
    void eventNotFoundTest() {
        long invalidEventId = Long.MAX_VALUE;
        String email = tom.getEmail();

        assertThrows(EventNotFoundException.class, () -> {
            registrationService.registerEvent(email, invalidEventId);
        });
    }

    @Test
    void userNotFoundTest() {
        long eventId = event.getId();
        String invalidEmail = "unknown@example.com";

        assertThrows(UserNotFoundException.class, () -> {
            registrationService.registerEvent(invalidEmail, eventId);
        });
    }

    private User createUser(String name, String email) {
        User user = User.builder()
                .name(name)
                .email(email)
                .passwordHash("test-password-hash")
                .role(UserRole.USER)
                .build();

        return userRepository.save(user);
    }

    private Event createEvent(String title, User creator) {
        Event event = Event.builder()
                .title(title)
                .category("SPORTS")
                .location("SBU Gym")
                .capacity(2)
                .creator(creator)
                .build();

        return eventRepository.save(event);
    }
}
