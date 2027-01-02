package com.playmate.services;

import com.playmate.model.*;
import com.playmate.repositories.EventRegistrationRepository;
import com.playmate.repositories.EventRepository;
import com.playmate.repositories.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doAnswer;

@SpringBootTest
@ActiveProfiles("test")
class RegistrationTransactionTest {

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    @MockitoSpyBean
    private EventRegistrationRepository eventRegistrationRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private User tom;
    private User john;
    private User alex;
    private Event event;

    @BeforeEach
    void setUp() {
        transactionTemplate.executeWithoutResult(status -> {
            tom = createUser("Tom", "tom@example.com");
            john = createUser("John", "john@example.com");
            alex = createUser("Alex", "alex@example.com");

            event = createEvent("Basketball", tom);

            registrationService.registerEvent(
                    tom.getEmail(), event.getId());

            registrationService.registerEvent(
                    john.getEmail(), event.getId());

            registrationService.registerEvent(
                    alex.getEmail(), event.getId());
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

    @Test
    void promotionFailureRollbackTest() {
        doAnswer(Invocation -> {
            entityManager.flush();
            throw new RuntimeException("Simulated promotion failure");
        }).when(eventRegistrationRepository)
                .findFirstByEventIdAndRegistrationStatusOrderByRegisteredAtAscUserIdAsc(
                        event.getId(), RegistrationStatus.WAITLISTED);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> registrationService.cancelRegistration(
                        tom.getEmail(), event.getId()));

        assertEquals("Simulated promotion failure",
                exception.getMessage());

        transactionTemplate.executeWithoutResult(status -> {

            EventRegistration tomResult = eventRegistrationRepository
                    .findByUserIdAndEventId(tom.getId(), event.getId())
                    .orElseThrow();

            EventRegistration johnResult = eventRegistrationRepository
                    .findByUserIdAndEventId(john.getId(), event.getId())
                    .orElseThrow();

            EventRegistration alexResult = eventRegistrationRepository
                    .findByUserIdAndEventId(alex.getId(), event.getId())
                    .orElseThrow();

            assertEquals(RegistrationStatus.CONFIRMED,
                    tomResult.getRegistrationStatus());

            assertEquals(RegistrationStatus.CONFIRMED,
                    johnResult.getRegistrationStatus());

            assertEquals(RegistrationStatus.WAITLISTED,
                    alexResult.getRegistrationStatus());

            assertEquals(2L, eventRegistrationRepository
                    .countByEventIdAndRegistrationStatus(
                            event.getId(), RegistrationStatus.CONFIRMED));

            assertEquals(1L, eventRegistrationRepository
                    .countByEventIdAndRegistrationStatus(
                            event.getId(), RegistrationStatus.WAITLISTED));
        });
    }

    @Test
    void cancellationAndPromotionRollbackTest() {
        doAnswer(invocation -> {
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void beforeCommit(boolean readOnly) {
                            entityManager.flush();

                            // Verify database changes before rollback
                            String tomStatus = (String) entityManager
                                    .createNativeQuery("""
                                        SELECT status FROM user_event
                                        WHERE user_id = :userId
                                        AND event_id = :eventId
                                        """)
                                    .setParameter("userId", tom.getId())
                                    .setParameter("eventId", event.getId())
                                    .getSingleResult();

                            String alexStatus = (String) entityManager
                                    .createNativeQuery("""
                                        SELECT status FROM user_event
                                        WHERE user_id = :userId
                                        AND event_id = :eventId
                                        """)
                                    .setParameter("userId", alex.getId())
                                    .setParameter("eventId", event.getId())
                                    .getSingleResult();

                            assertEquals("CANCELLED", tomStatus);
                            assertEquals("CONFIRMED", alexStatus);

                            throw new RuntimeException(
                                    "Simulated commit failure");
                        }
                    }
            );

            return eventRegistrationRepository
                    .findByEventIdAndRegistrationStatusOrderByRegisteredAtAscUserIdAsc(
                            event.getId(), RegistrationStatus.WAITLISTED)
                    .stream()
                    .findFirst();

        }).when(eventRegistrationRepository)
                .findFirstByEventIdAndRegistrationStatusOrderByRegisteredAtAscUserIdAsc(
                        event.getId(), RegistrationStatus.WAITLISTED);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> registrationService.cancelRegistration(
                        tom.getEmail(), event.getId()));

        assertEquals("Simulated commit failure", exception.getMessage());

        transactionTemplate.executeWithoutResult(status -> {
            EventRegistration tomResult = eventRegistrationRepository
                    .findByUserIdAndEventId(tom.getId(), event.getId())
                    .orElseThrow();

            EventRegistration johnResult = eventRegistrationRepository
                    .findByUserIdAndEventId(john.getId(), event.getId())
                    .orElseThrow();

            EventRegistration alexResult = eventRegistrationRepository
                    .findByUserIdAndEventId(alex.getId(), event.getId())
                    .orElseThrow();

            assertEquals(RegistrationStatus.CONFIRMED,
                    tomResult.getRegistrationStatus());

            assertEquals(RegistrationStatus.CONFIRMED,
                    johnResult.getRegistrationStatus());

            assertEquals(RegistrationStatus.WAITLISTED,
                    alexResult.getRegistrationStatus());

            assertEquals(2L, eventRegistrationRepository
                    .countByEventIdAndRegistrationStatus(
                            event.getId(), RegistrationStatus.CONFIRMED));

            assertEquals(1L, eventRegistrationRepository
                    .countByEventIdAndRegistrationStatus(
                            event.getId(), RegistrationStatus.WAITLISTED));
        });
    }

    @AfterEach
    void tearDown() {
        transactionTemplate.executeWithoutResult(status -> {
            if (event != null) {
                eventRepository.deleteById(event.getId());
                entityManager.flush();
            }

            if (tom != null) {
                userRepository.deleteById(tom.getId());
            }

            if (john != null) {
                userRepository.deleteById(john.getId());
            }

            if (alex != null) {
                userRepository.deleteById(alex.getId());
            }
        });
    }
}
