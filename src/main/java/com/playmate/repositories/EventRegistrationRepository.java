package com.playmate.repositories;

import com.playmate.model.EventRegistration;
import com.playmate.model.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {
    boolean existsByUserIdAndEventId(Long userId, Long eventId);

    Optional<EventRegistration> findByUserIdAndEventId(Long userId, Long eventId);

    long countByEventIdAndRegistrationStatus(
            Long eventId, RegistrationStatus registrationStatus);

    List<EventRegistration> findByEventIdAndRegistrationStatusOrderByRegisteredAtAscUserIdAsc(
            Long eventId, RegistrationStatus registrationStatus
    );

    Optional<EventRegistration>
    findFirstByEventIdAndRegistrationStatusOrderByRegisteredAtAscUserIdAsc(
            long eventId, RegistrationStatus status);
}
