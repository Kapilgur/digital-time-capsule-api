package com.kapil.timecapsule.business.dto;

import com.kapil.timecapsule.data.entity.Enums.ContentType;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public final class ContentDtos {
    private ContentDtos() {}

    public record CreateRequest(
            @NotNull ContentType type,
            @NotBlank @Size(max = 160) String title,
            @NotBlank @Size(max = 20000) String body,
            @NotNull Long createdByUserId) {}

    public record UpdateRequest(
            @NotNull ContentType type,
            @NotBlank @Size(max = 160) String title,
            @NotBlank @Size(max = 20000) String body) {}

    public record Response(
            Long id,
            Long capsuleId,
            ContentType type,
            String title,
            String body,
            boolean hidden,
            UserDtos.Summary createdBy,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {}
}
