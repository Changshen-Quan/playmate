package com.playmate.controllers;

import com.playmate.dto.UserDto;
import com.playmate.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser(Authentication authentication) {
        String email = authentication.getName();

        UserDto userDto = userService.getUserByEmail(email);

        return ResponseEntity.ok(userDto);
    }
}
