package com.playmate.mappers;

import com.playmate.dto.RegisterUserRequest;
import com.playmate.dto.UserDto;
import com.playmate.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getName(),
                user.getEmail(), user.getRole(), user.getCreatedAt());
    }

    public User toEntity(RegisterUserRequest registerUserRequest) {
        User user = new User();

        user.setName(registerUserRequest.name());
        user.setEmail(registerUserRequest.email());

        return user;
    }

}
