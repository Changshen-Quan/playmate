package com.playmate.services;

import com.playmate.dto.RegisterUserRequest;
import com.playmate.dto.UserDto;
import com.playmate.exceptions.DuplicateEmailException;
import com.playmate.mappers.UserMapper;
import com.playmate.model.User;
import com.playmate.repositories.UserRepository;
import org.hibernate.exception.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDto registerUser(RegisterUserRequest registerUserRequest) {

        if (userRepository.existsByEmail(registerUserRequest.email())) {
            throw new DuplicateEmailException("Email is already registered.");
        }

        User user = userMapper.toEntity(registerUserRequest);

        user.setPasswordHash(
                passwordEncoder.encode(registerUserRequest.password()));

        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException exception) {

            Throwable cause = exception.getCause();

            while (cause != null) {

                if (cause instanceof ConstraintViolationException violation) {

                    String constraintName = violation.getConstraintName();

                    if ("email".equals(constraintName)
                        || "users.email".equals(constraintName)) {

                        throw new DuplicateEmailException(
                                "Email is already registered."
                        );
                    }
                }

                cause = cause.getCause();
            }

            throw exception;
        }

        return userMapper.toDto(user);
    }

    public UserDto getUserByEmail(String email) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        return userMapper.toDto(user);
    }
}
