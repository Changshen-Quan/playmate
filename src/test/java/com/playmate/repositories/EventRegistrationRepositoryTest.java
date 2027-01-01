
package com.playmate.repositories;

import com.playmate.model.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class EventRegistrationRepositoryTest {

    @Autowired
    private EventRegistrationRepository eventRegistrationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private EntityManager entityManager;

    private User user;
    private Event event;

    @BeforeEach
    void setUp() {
        user = createUser("Tom", "tom@example.com");
        event = createEvent("Basketball", user);
    }

    @Test
    void saveRegistrationTest() {
        EventRegistration registration = EventRegistration.builder()
                .user(user)
                .event(event)
                .registrationStatus(RegistrationStatus.CONFIRMED)
                .registeredAt(Instant.now().truncatedTo(ChronoUnit.SECONDS))
                .build();

        registration = eventRegistrationRepository.save(registration);

        entityManager.flush();
        entityManager.clear();

        EventRegistration result = eventRegistrationRepository
                .findById(registration.getId())
                .orElseThrow();

        assertNotNull(result.getId());
        assertTrue(result.getId() > 0);
        assertEquals(user.getId(), result.getUser().getId());
        assertEquals(event.getId(), result.getEvent().getId());
        assertEquals(RegistrationStatus.CONFIRMED,
                result.getRegistrationStatus());
        assertNotNull(result.getRegisteredAt());
    }

    @Test
    void existsRegistrationTest() {
        assertFalse(eventRegistrationRepository.existsByUserIdAndEventId(
                user.getId(), event.getId()));

        EventRegistration registration = EventRegistration.builder()
                .user(user)
                .event(event)
                .registrationStatus(RegistrationStatus.CONFIRMED)
                .registeredAt(Instant.now().truncatedTo(ChronoUnit.SECONDS))
                .build();

        eventRegistrationRepository.save(registration);

        entityManager.flush();
        entityManager.clear();

        assertTrue(eventRegistrationRepository.existsByUserIdAndEventId(
                user.getId(), event.getId()));
    }

    @Test
    void findByUserIdAndEventId() {
        assertEquals(Optional.empty(),
                eventRegistrationRepository.findByUserIdAndEventId(
                        user.getId(), event.getId()));

        EventRegistration registration = EventRegistration.builder()
                .user(user)
                .event(event)
                .registrationStatus(RegistrationStatus.CONFIRMED)
                .registeredAt(Instant.now().truncatedTo(ChronoUnit.SECONDS))
                .build();

        registration = eventRegistrationRepository.save(registration);

        entityManager.flush();
        entityManager.clear();

        EventRegistration result = eventRegistrationRepository
                .findByUserIdAndEventId(user.getId(), event.getId())
                .orElseThrow();

        assertEquals(registration.getId(), result.getId());
        assertEquals(user.getId(), result.getUser().getId());
        assertEquals(event.getId(), result.getEvent().getId());
        assertEquals(RegistrationStatus.CONFIRMED,
                result.getRegistrationStatus());
        assertNotNull(result.getRegisteredAt());
        assertEquals(registration.getRegisteredAt(), result.getRegisteredAt());
    }

    @Test
    void countByEventIdAndRegistrationStatus() {
        assertEquals(0L,
                eventRegistrationRepository.countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.CONFIRMED));

        User john = createUser("John", "john@example.com");
        User alex = createUser("Alex", "alex@example.com");
        User jack = createUser("Jack", "jack@example.com");
        User leo = createUser("Leo", "leo@example.com");

        Event soccer = createEvent("Soccer", leo);

        createRegistration(user, event, RegistrationStatus.CONFIRMED);
        createRegistration(john, event, RegistrationStatus.CONFIRMED);
        createRegistration(alex, event, RegistrationStatus.WAITLISTED);
        createRegistration(jack, event, RegistrationStatus.CANCELLED);
        createRegistration(leo, soccer, RegistrationStatus.CONFIRMED);

        entityManager.flush();
        entityManager.clear();

        assertEquals(2L,
                eventRegistrationRepository.countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.CONFIRMED));

        assertEquals(1L,
                eventRegistrationRepository.countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.WAITLISTED));

        assertEquals(1L,
                eventRegistrationRepository.countByEventIdAndRegistrationStatus(
                        event.getId(), RegistrationStatus.CANCELLED));

        assertEquals(1L,
                eventRegistrationRepository.countByEventIdAndRegistrationStatus(
                        soccer.getId(), RegistrationStatus.CONFIRMED));

        assertEquals(0L,
                eventRegistrationRepository.countByEventIdAndRegistrationStatus(
                        soccer.getId(), RegistrationStatus.WAITLISTED));
    }

    @Test
    void waitlistOrderTest() {
        User john = createUser("John", "john@example.com");
        User alex = createUser("Alex", "alex@example.com");
        User jack = createUser("Jack", "jack@example.com");
        User leo = createUser("Leo", "leo@example.com");
        User mike = createUser("Mike", "mike@example.com");

        Event soccer = createEvent("Soccer", leo);

        assertTrue(eventRegistrationRepository
                .findByEventIdAndRegistrationStatusOrderByRegisteredAtAscUserIdAsc(
                        event.getId(), RegistrationStatus.WAITLISTED)
                .isEmpty());

        EventRegistration tomRegistration =
                createRegistration(user, event, RegistrationStatus.WAITLISTED);

        EventRegistration johnRegistration =
                createRegistration(john, event, RegistrationStatus.WAITLISTED);

        EventRegistration alexRegistration =
                createRegistration(alex, event, RegistrationStatus.WAITLISTED);

        EventRegistration jackRegistration =
                createRegistration(jack, event, RegistrationStatus.CONFIRMED);

        EventRegistration leoRegistration =
                createRegistration(leo, soccer, RegistrationStatus.WAITLISTED);

        EventRegistration mikeRegistration =
                createRegistration(mike, event, RegistrationStatus.WAITLISTED);

        tomRegistration.setRegisteredAt(Instant.parse("2026-12-29T10:30:00Z"));
        johnRegistration.setRegisteredAt(Instant.parse("2026-12-29T10:00:00Z"));
        alexRegistration.setRegisteredAt(Instant.parse("2026-12-29T10:15:00Z"));
        jackRegistration.setRegisteredAt(Instant.parse("2026-12-29T09:00:00Z"));
        leoRegistration.setRegisteredAt(Instant.parse("2026-12-29T09:30:00Z"));
        mikeRegistration.setRegisteredAt(Instant.parse("2026-12-29T10:00:00Z"));

        entityManager.flush();
        entityManager.clear();

        List<EventRegistration> result = eventRegistrationRepository
                .findByEventIdAndRegistrationStatusOrderByRegisteredAtAscUserIdAsc(
                        event.getId(), RegistrationStatus.WAITLISTED);

        assertEquals(4, result.size());

        assertEquals(johnRegistration.getId(), result.get(0).getId());
        assertEquals(mikeRegistration.getId(), result.get(1).getId());
        assertEquals(alexRegistration.getId(), result.get(2).getId());
        assertEquals(tomRegistration.getId(), result.get(3).getId());
    }

    @Test
    void duplicateRegistrationTest() {
        createRegistration(user, event, RegistrationStatus.CONFIRMED);

        assertThrows(DataIntegrityViolationException.class, () -> {
            createRegistration(user, event, RegistrationStatus.WAITLISTED);
            eventRegistrationRepository.flush();
        });
    }

    @Test
    void invalidUserForeignKeyTest() {
        User invalidUser = userRepository.getReferenceById(999999L);

        assertThrows(DataIntegrityViolationException.class, () -> {
            createRegistration(
                    invalidUser,
                    event,
                    RegistrationStatus.CONFIRMED
            );

            eventRegistrationRepository.flush();
        });
    }

    @Test
    void invalidEventForeignKeyTest() {
        Event invalidEvent = eventRepository.getReferenceById(999999L);

        assertThrows(DataIntegrityViolationException.class, () -> {
            createRegistration(
                    user,
                    invalidEvent,
                    RegistrationStatus.CONFIRMED
            );

            eventRegistrationRepository.flush();
        });
    }

    @Test
    void nullUserTest() {
        assertThrows(DataIntegrityViolationException.class, () -> {
            createRegistration(
                    null,
                    event,
                    RegistrationStatus.CONFIRMED
            );

            eventRegistrationRepository.flush();
        });
    }

    @Test
    void nullEventTest() {
        assertThrows(DataIntegrityViolationException.class, () -> {
            createRegistration(
                    user,
                    null,
                    RegistrationStatus.CONFIRMED
            );

            eventRegistrationRepository.flush();
        });
    }

    @Test
    void nullRegistrationStatusTest() {
        assertThrows(DataIntegrityViolationException.class, () -> {
            createRegistration(
                    user,
                    event,
                    null
            );

            eventRegistrationRepository.flush();
        });
    }

    @Test
    void invalidRegistrationStatusTest() {
        assertThrows(PersistenceException.class, () -> {
            entityManager.createNativeQuery("""
                INSERT INTO user_event (user_id, event_id, status)
                VALUES (:userId, :eventId, 'INVALID')
                """)
                    .setParameter("userId", user.getId())
                    .setParameter("eventId", event.getId())
                    .executeUpdate();
        });
    }

    @Test
    void deleteEventCascadeTest() {
        User john = createUser("John", "john@example.com");

        EventRegistration tomRegistration =
                createRegistration(user, event, RegistrationStatus.CONFIRMED);

        EventRegistration johnRegistration =
                createRegistration(john, event, RegistrationStatus.WAITLISTED);

        entityManager.flush();

        assertTrue(eventRepository.existsById(event.getId()));
        assertTrue(eventRegistrationRepository.existsById(tomRegistration.getId()));
        assertTrue(eventRegistrationRepository.existsById(johnRegistration.getId()));

        entityManager.flush();
        entityManager.clear();

        eventRepository.deleteById(event.getId());

        entityManager.flush();
        entityManager.clear();

        assertFalse(eventRepository.existsById(event.getId()));

        assertFalse(eventRegistrationRepository.existsById(tomRegistration.getId()));
        assertFalse(eventRegistrationRepository.existsById(johnRegistration.getId()));

        assertTrue(userRepository.existsById(user.getId()));
        assertTrue(userRepository.existsById(john.getId()));
    }

    @Test
    void deleteUserRestrictTest() {
        User john = createUser("John", "john@example.com");

        createRegistration(john, event, RegistrationStatus.WAITLISTED);

        entityManager.flush();
        entityManager.clear();

        assertThrows(DataIntegrityViolationException.class, () -> {
            userRepository.delete(john);
            userRepository.flush();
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
                .capacity(5)
                .creator(creator)
                .build();

        return eventRepository.save(event);
    }

    private EventRegistration createRegistration(
            User user, Event event, RegistrationStatus status) {

        EventRegistration registration = EventRegistration.builder()
                .user(user)
                .event(event)
                .registrationStatus(status)
                .registeredAt(Instant.now().truncatedTo(ChronoUnit.SECONDS))
                .build();

        return eventRegistrationRepository.save(registration);
    }
}
