package com.kapil.timecapsule.business.dto;

import com.kapil.timecapsule.data.entity.Enums.CapsuleStatus;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public final class CapsuleDtos {
    private CapsuleDtos() {}

    public record CreateRequest(
            @NotBlank @Size(max = 160) String title,
            @Size(max = 2000) String description,
            @NotNull Long ownerId) {}

    public record UpdateRequest(
            @NotBlank @Size(max = 160) String title,
            @Size(max = 2000) String description) {}

    public record Response(
            Long id,
            String title,
            String description,
            CapsuleStatus status,
            UserDtos.Summary owner,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            LocalDateTime lockedAt,
            LocalDateTime unlockedAt) {}

    public record AuditResponse(
            Long id,
            String action,
            String details,
            String userEmail,
            LocalDateTime createdAt) {}
}
