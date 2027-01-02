package com.playmate.services;

import com.playmate.dto.RegistrationDto;
import com.playmate.exceptions.DuplicateRegistrationException;
import com.playmate.exceptions.EventNotFoundException;
import com.playmate.exceptions.RegistrationNotFoundException;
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
import java.util.List;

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

    @Test
    void cancelConfirmedRegistrationTest() {
        RegistrationDto registration =
                registrationService.registerEvent(
                        tom.getEmail(), event.getId());

        entityManager.flush();
        entityManager.clear();

        Instant originalRegisteredAt = eventRegistrationRepository
                .findByUserIdAndEventId(tom.getId(), event.getId())
                .orElseThrow()
                .getRegisteredAt();

        registrationService.cancelRegistration(
                tom.getEmail(), event.getId());

        entityManager.flush();
        entityManager.clear();

        EventRegistration result = eventRegistrationRepository
                .findByUserIdAndEventId(tom.getId(), event.getId())
                .orElseThrow();

        assertEquals(RegistrationStatus.CANCELLED,
                result.getRegistrationStatus());

        assertEquals(registration.id(), result.getId());

        assertEquals(originalRegisteredAt, result.getRegisteredAt());

        assertEquals(0L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.CONFIRMED));
    }

    @Test
    void cancelWaitlistedRegistrationTest() {
        registrationService.registerEvent(tom.getEmail(), event.getId());
        registrationService.registerEvent(john.getEmail(), event.getId());

        RegistrationDto registration =
                registrationService.registerEvent(
                        alex.getEmail(), event.getId());

        registrationService.registerEvent(jack.getEmail(), event.getId());

        registrationService.cancelRegistration(
                alex.getEmail(), event.getId());

        entityManager.flush();
        entityManager.clear();

        EventRegistration result = eventRegistrationRepository
                .findByUserIdAndEventId(alex.getId(), event.getId())
                .orElseThrow();

        assertEquals(RegistrationStatus.CANCELLED,
                result.getRegistrationStatus());

        assertEquals(registration.id(), result.getId());

        assertEquals(2L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.CONFIRMED));

        assertEquals(1L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.WAITLISTED));

        EventRegistration jackRegistration = eventRegistrationRepository
                .findByUserIdAndEventId(jack.getId(), event.getId())
                .orElseThrow();

        assertEquals(RegistrationStatus.WAITLISTED,
                jackRegistration.getRegistrationStatus());
    }

    @Test
    void cancelNonExistingRegistrationTest() {
        registrationService.registerEvent(
                john.getEmail(), event.getId());

        assertThrows(RegistrationNotFoundException.class,
                () -> registrationService.cancelRegistration(
                        tom.getEmail(), event.getId()));

        entityManager.flush();
        entityManager.clear();

        EventRegistration johnRegistration = eventRegistrationRepository
                .findByUserIdAndEventId(john.getId(), event.getId())
                .orElseThrow();

        assertEquals(RegistrationStatus.CONFIRMED,
                johnRegistration.getRegistrationStatus());

        assertEquals(1L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.CONFIRMED));
    }

    @Test
    void duplicateCancellationTest() {
        RegistrationDto registration =
                registrationService.registerEvent(
                        tom.getEmail(), event.getId());

        registrationService.cancelRegistration(
                tom.getEmail(), event.getId());

        entityManager.flush();
        entityManager.clear();

        assertThrows(RegistrationNotFoundException.class,
                () -> registrationService.cancelRegistration(
                        tom.getEmail(), event.getId()));

        entityManager.flush();
        entityManager.clear();

        EventRegistration result = eventRegistrationRepository
                .findByUserIdAndEventId(tom.getId(), event.getId())
                .orElseThrow();

        assertEquals(RegistrationStatus.CANCELLED,
                result.getRegistrationStatus());

        assertEquals(registration.id(), result.getId());

        assertEquals(0L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.CONFIRMED));
    }

    @Test
    void cancelAndReRegisterTest() {
        RegistrationDto originalRegistration =
                registrationService.registerEvent(
                        tom.getEmail(), event.getId());

        Instant originalTime = Instant.parse("2026-12-29T10:00:00Z");

        EventRegistration existingRegistration = eventRegistrationRepository
                .findByUserIdAndEventId(tom.getId(), event.getId())
                .orElseThrow();

        existingRegistration.setRegisteredAt(originalTime);

        registrationService.cancelRegistration(
                tom.getEmail(), event.getId());

        RegistrationDto newRegistration =
                registrationService.registerEvent(
                        tom.getEmail(), event.getId());

        entityManager.flush();
        entityManager.clear();

        EventRegistration result = eventRegistrationRepository
                .findByUserIdAndEventId(tom.getId(), event.getId())
                .orElseThrow();

        assertEquals(RegistrationStatus.CONFIRMED,
                newRegistration.status());

        assertEquals(originalRegistration.id(), newRegistration.id());

        assertEquals(RegistrationStatus.CONFIRMED,
                result.getRegistrationStatus());

        assertEquals(originalRegistration.id(), result.getId());

        assertTrue(result.getRegisteredAt().isAfter(originalTime));

        assertEquals(1L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.CONFIRMED));
    }

    @Test
    void cancelWaitlistedPreservesQueueOrderTest() {
        User bob = createUser("Bob", "bob@example.com");

        registrationService.registerEvent(tom.getEmail(), event.getId());
        registrationService.registerEvent(john.getEmail(), event.getId());

        RegistrationDto alexRegistration =
                registrationService.registerEvent(alex.getEmail(), event.getId());

        registrationService.registerEvent(jack.getEmail(), event.getId());

        RegistrationDto bobRegistration =
                registrationService.registerEvent(bob.getEmail(), event.getId());

        eventRegistrationRepository
                .findByUserIdAndEventId(alex.getId(), event.getId())
                .orElseThrow()
                .setRegisteredAt(Instant.parse("2026-12-29T10:00:00Z"));

        eventRegistrationRepository
                .findByUserIdAndEventId(jack.getId(), event.getId())
                .orElseThrow()
                .setRegisteredAt(Instant.parse("2026-12-29T10:05:00Z"));

        eventRegistrationRepository
                .findByUserIdAndEventId(bob.getId(), event.getId())
                .orElseThrow()
                .setRegisteredAt(Instant.parse("2026-12-29T10:10:00Z"));

        registrationService.cancelRegistration(
                jack.getEmail(), event.getId());

        entityManager.flush();
        entityManager.clear();

        List<EventRegistration> waitlist = eventRegistrationRepository
                .findByEventIdAndRegistrationStatusOrderByRegisteredAtAscUserIdAsc(
                        event.getId(), RegistrationStatus.WAITLISTED);

        assertEquals(2, waitlist.size());

        assertEquals(alex.getId(), waitlist.get(0).getUser().getId());
        assertEquals(bob.getId(), waitlist.get(1).getUser().getId());

        assertEquals(alexRegistration.id(), waitlist.get(0).getId());
        assertEquals(bobRegistration.id(), waitlist.get(1).getId());

        EventRegistration jackRegistration = eventRegistrationRepository
                .findByUserIdAndEventId(jack.getId(), event.getId())
                .orElseThrow();

        assertEquals(RegistrationStatus.CANCELLED,
                jackRegistration.getRegistrationStatus());

        assertEquals(2L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.CONFIRMED));
    }

    @Test
    void automaticPromotionTest() {
        registrationService.registerEvent(
                tom.getEmail(), event.getId());

        registrationService.registerEvent(
                john.getEmail(), event.getId());

        RegistrationDto alexDto = registrationService.registerEvent(
                alex.getEmail(), event.getId());

        entityManager.flush();
        entityManager.clear();

        EventRegistration originalAlex = eventRegistrationRepository
                .findById(alexDto.id())
                .orElseThrow();

        Instant originalRegisteredAt = originalAlex.getRegisteredAt();

        assertEquals(RegistrationStatus.WAITLISTED,
                originalAlex.getRegistrationStatus());

        registrationService.cancelRegistration(
                tom.getEmail(), event.getId());

        entityManager.flush();
        entityManager.clear();

        EventRegistration tomRegistration = eventRegistrationRepository
                .findByUserIdAndEventId(tom.getId(), event.getId())
                .orElseThrow();

        EventRegistration johnRegistration = eventRegistrationRepository
                .findByUserIdAndEventId(john.getId(), event.getId())
                .orElseThrow();

        EventRegistration alexRegistration = eventRegistrationRepository
                .findByUserIdAndEventId(alex.getId(), event.getId())
                .orElseThrow();

        assertEquals(RegistrationStatus.CANCELLED,
                tomRegistration.getRegistrationStatus());

        assertEquals(RegistrationStatus.CONFIRMED,
                johnRegistration.getRegistrationStatus());

        assertEquals(RegistrationStatus.CONFIRMED,
                alexRegistration.getRegistrationStatus());

        assertEquals(alexDto.id(), alexRegistration.getId());

        assertEquals(originalRegisteredAt,
                alexRegistration.getRegisteredAt());

        assertEquals(2L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.CONFIRMED));

        assertEquals(0L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.WAITLISTED));
    }

    @Test
    void fifoPromotionTest() {
        registrationService.registerEvent(
                tom.getEmail(), event.getId());

        registrationService.registerEvent(
                john.getEmail(), event.getId());

        RegistrationDto alexDto = registrationService.registerEvent(
                alex.getEmail(), event.getId());

        RegistrationDto jackDto = registrationService.registerEvent(
                jack.getEmail(), event.getId());

        EventRegistration alexRegistration = eventRegistrationRepository
                .findById(alexDto.id())
                .orElseThrow();

        EventRegistration jackRegistration = eventRegistrationRepository
                .findById(jackDto.id())
                .orElseThrow();

        alexRegistration.setRegisteredAt(
                Instant.parse("2026-12-29T10:01:00Z"));

        jackRegistration.setRegisteredAt(
                Instant.parse("2026-12-29T10:00:00Z"));

        entityManager.flush();
        entityManager.clear();

        registrationService.cancelRegistration(
                tom.getEmail(), event.getId());

        entityManager.flush();
        entityManager.clear();

        EventRegistration tomResult = eventRegistrationRepository
                .findByUserIdAndEventId(tom.getId(), event.getId())
                .orElseThrow();

        EventRegistration johnResult = eventRegistrationRepository
                .findByUserIdAndEventId(john.getId(), event.getId())
                .orElseThrow();

        EventRegistration alexResult = eventRegistrationRepository
                .findByUserIdAndEventId(alex.getId(), event.getId())
                .orElseThrow();

        EventRegistration jackResult = eventRegistrationRepository
                .findByUserIdAndEventId(jack.getId(), event.getId())
                .orElseThrow();

        assertEquals(jackDto.id(), jackResult.getId());

        assertEquals(RegistrationStatus.CONFIRMED,
                jackResult.getRegistrationStatus());

        assertEquals(RegistrationStatus.WAITLISTED,
                alexResult.getRegistrationStatus());

        assertEquals(RegistrationStatus.CONFIRMED,
                johnResult.getRegistrationStatus());

        assertEquals(RegistrationStatus.CANCELLED,
                tomResult.getRegistrationStatus());

        assertEquals(2L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.CONFIRMED));

        assertEquals(1L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.WAITLISTED));
    }

    @Test
    void sameRegisteredAtPromotionTest() {
        registrationService.registerEvent(
                tom.getEmail(), event.getId());

        registrationService.registerEvent(
                john.getEmail(), event.getId());

        RegistrationDto jackDto = registrationService.registerEvent(
                jack.getEmail(), event.getId());

        RegistrationDto alexDto = registrationService.registerEvent(
                alex.getEmail(), event.getId());

        EventRegistration jackRegistration = eventRegistrationRepository
                .findById(jackDto.id())
                .orElseThrow();

        EventRegistration alexRegistration = eventRegistrationRepository
                .findById(alexDto.id())
                .orElseThrow();

        Instant sameTime = Instant.parse("2026-12-29T10:00:00Z");

        jackRegistration.setRegisteredAt(sameTime);
        alexRegistration.setRegisteredAt(sameTime);

        assertTrue(alex.getId() < jack.getId());

        entityManager.flush();
        entityManager.clear();

        registrationService.cancelRegistration(
                tom.getEmail(), event.getId());

        entityManager.flush();
        entityManager.clear();

        EventRegistration tomResult = eventRegistrationRepository
                .findByUserIdAndEventId(tom.getId(), event.getId())
                .orElseThrow();

        EventRegistration johnResult = eventRegistrationRepository
                .findByUserIdAndEventId(john.getId(), event.getId())
                .orElseThrow();

        EventRegistration alexResult = eventRegistrationRepository
                .findByUserIdAndEventId(alex.getId(), event.getId())
                .orElseThrow();

        EventRegistration jackResult = eventRegistrationRepository
                .findByUserIdAndEventId(jack.getId(), event.getId())
                .orElseThrow();

        assertEquals(RegistrationStatus.CONFIRMED,
                alexResult.getRegistrationStatus());

        assertEquals(RegistrationStatus.WAITLISTED,
                jackResult.getRegistrationStatus());

        assertEquals(alexDto.id(), alexResult.getId());
        assertEquals(jackDto.id(), jackResult.getId());

        assertEquals(RegistrationStatus.CONFIRMED,
                johnResult.getRegistrationStatus());

        assertEquals(RegistrationStatus.CANCELLED,
                tomResult.getRegistrationStatus());

        assertEquals(2L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.CONFIRMED));

        assertEquals(1L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.WAITLISTED));
    }

    @Test
    void sequentialPromotionTest() {
        registrationService.registerEvent(
                tom.getEmail(), event.getId());

        registrationService.registerEvent(
                john.getEmail(), event.getId());

        RegistrationDto alexDto = registrationService.registerEvent(
                alex.getEmail(), event.getId());

        RegistrationDto jackDto = registrationService.registerEvent(
                jack.getEmail(), event.getId());

        EventRegistration alexRegistration = eventRegistrationRepository
                .findById(alexDto.id())
                .orElseThrow();

        EventRegistration jackRegistration = eventRegistrationRepository
                .findById(jackDto.id())
                .orElseThrow();

        alexRegistration.setRegisteredAt(
                Instant.parse("2026-12-29T10:00:00Z"));

        jackRegistration.setRegisteredAt(
                Instant.parse("2026-12-29T10:01:00Z"));

        entityManager.flush();
        entityManager.clear();

        registrationService.cancelRegistration(
                tom.getEmail(), event.getId());

        entityManager.flush();
        entityManager.clear();

        EventRegistration tomResult = eventRegistrationRepository
                .findByUserIdAndEventId(tom.getId(), event.getId())
                .orElseThrow();

        EventRegistration johnResult = eventRegistrationRepository
                .findByUserIdAndEventId(john.getId(), event.getId())
                .orElseThrow();

        EventRegistration alexResult = eventRegistrationRepository
                .findById(alexDto.id())
                .orElseThrow();

        EventRegistration jackResult = eventRegistrationRepository
                .findById(jackDto.id())
                .orElseThrow();

        assertEquals(RegistrationStatus.CANCELLED,
                tomResult.getRegistrationStatus());

        assertEquals(RegistrationStatus.CONFIRMED,
                johnResult.getRegistrationStatus());

        assertEquals(RegistrationStatus.CONFIRMED,
                alexResult.getRegistrationStatus());

        assertEquals(RegistrationStatus.WAITLISTED,
                jackResult.getRegistrationStatus());

        assertEquals(2L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.CONFIRMED));

        assertEquals(1L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.WAITLISTED));

        registrationService.cancelRegistration(
                john.getEmail(), event.getId());

        entityManager.flush();
        entityManager.clear();

        tomResult = eventRegistrationRepository
                .findByUserIdAndEventId(tom.getId(), event.getId())
                .orElseThrow();

        johnResult = eventRegistrationRepository
                .findByUserIdAndEventId(john.getId(), event.getId())
                .orElseThrow();

        alexResult = eventRegistrationRepository
                .findById(alexDto.id())
                .orElseThrow();

        jackResult = eventRegistrationRepository
                .findById(jackDto.id())
                .orElseThrow();

        assertEquals(RegistrationStatus.CANCELLED,
                tomResult.getRegistrationStatus());

        assertEquals(RegistrationStatus.CANCELLED,
                johnResult.getRegistrationStatus());

        assertEquals(RegistrationStatus.CONFIRMED,
                alexResult.getRegistrationStatus());

        assertEquals(RegistrationStatus.CONFIRMED,
                jackResult.getRegistrationStatus());

        assertEquals(2L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.CONFIRMED));

        assertEquals(0L, eventRegistrationRepository
                .countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.WAITLISTED));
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
