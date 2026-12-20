package com.chmoreira.userservice.mapper;

import com.chmoreira.userservice.dto.UserResponse;
import com.chmoreira.userservice.entity.User;

public final class UserMapper {
    private UserMapper() {}

    public static UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt());
    }
}
