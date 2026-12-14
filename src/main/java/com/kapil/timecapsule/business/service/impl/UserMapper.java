package com.kapil.timecapsule.business.service.impl;

import com.kapil.timecapsule.business.dto.UserDtos;
import com.kapil.timecapsule.data.entity.User;

final class UserMapper {
    private UserMapper() {}

    static UserDtos.Summary summary(User user) {
        return new UserDtos.Summary(user.getId(), user.getName(), user.getEmail());
    }

    static UserDtos.Response response(User user) {
        return new UserDtos.Response(user.getId(), user.getName(), user.getEmail(), user.isActive(), user.getCreatedAt());
    }
}
