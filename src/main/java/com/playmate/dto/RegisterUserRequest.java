package com.playmate.dto;

import com.playmate.validation.ValidPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterUserRequest(
        @NotBlank(message = "Name is required.")
        @Size(min=2, max=50)
        String name,

        @NotBlank(message = "Email is required.")
        @Email
        @Size(max=255)
        String email,

        @NotBlank(message = "Password is required.")
        @Size(min=8, message = "Password must be at least 8 characters.")
        @ValidPassword
        String password
) {
}
