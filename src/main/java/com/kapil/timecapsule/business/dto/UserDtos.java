package com.kapil.timecapsule.business.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public final class UserDtos {
    private UserDtos() {}

    public record Request(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 180) String email) {}

    public record Response(
            Long id,
            String name,
            String email,
            boolean active,
            LocalDateTime createdAt) {}

    public record Summary(Long id, String name, String email) {}
}
