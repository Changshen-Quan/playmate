package com.playmate.controllers;

import com.playmate.dto.RegistrationDto;
import com.playmate.services.RegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/events")
public class RegistrationController {
    private final RegistrationService registrationService;

    @PostMapping("/{eventId}/registrations")
    public ResponseEntity<RegistrationDto> registerEvent(@PathVariable long eventId,
                                                         Authentication authentication) {
        String email = authentication.getName();

        RegistrationDto registrationDto = registrationService.registerEvent(email, eventId);

        return ResponseEntity.status(HttpStatus.CREATED).body(registrationDto);
    }

    @DeleteMapping("/{eventId}/registrations")
    public ResponseEntity<Void> cancelRegistration(@PathVariable long eventId,
                                                   Authentication authentication) {
        String email = authentication.getName();

        registrationService.cancelRegistration(email, eventId);

        return ResponseEntity.noContent().build();
    }

}
