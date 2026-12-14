package com.kapil.timecapsule.business.dto;

import com.kapil.timecapsule.data.entity.Enums.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public final class MemberDtos {
    private MemberDtos() {}

    public record InviteRequest(
            @NotBlank @Email @Size(max = 180) String email,
            @NotNull MemberRole role) {}

    public record RoleRequest(@NotNull MemberRole role) {}

    public record Response(
            Long id,
            Long capsuleId,
            Long userId,
            String email,
            MemberRole role,
            InvitationStatus status,
            LocalDateTime invitedAt,
            LocalDateTime respondedAt) {}
}
