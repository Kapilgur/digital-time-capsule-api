package com.kapil.timecapsule.business.service.impl;

import com.kapil.timecapsule.business.dto.MemberDtos.*;
import com.kapil.timecapsule.business.exception.*;
import com.kapil.timecapsule.business.service.*;
import com.kapil.timecapsule.data.entity.*;
import com.kapil.timecapsule.data.entity.Enums.*;
import com.kapil.timecapsule.data.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class MemberServiceImpl implements MemberService {
    private final CapsuleMemberRepository members;
    private final UserRepository users;
    private final LookupService lookup;
    private final NotificationPublisher notifications;
    private final AuditService audit;

    public MemberServiceImpl(CapsuleMemberRepository members, UserRepository users, LookupService lookup,
                             NotificationPublisher notifications, AuditService audit) {
        this.members = members;
        this.users = users;
        this.lookup = lookup;
        this.notifications = notifications;
        this.audit = audit;
    }

    @Override @Transactional
    public Response invite(Long capsuleId, InviteRequest request) {
        Capsule capsule = editable(capsuleId);
        if (request.role() == MemberRole.OWNER) throw new BusinessException("OWNER role cannot be assigned");
        if (members.findByCapsuleIdAndEmailIgnoreCase(capsuleId, request.email()).isPresent())
            throw new BusinessException("This email is already a member or has an invitation");
        String email = request.email().trim().toLowerCase();
        User invitee = users.findByEmailIgnoreCase(email).orElse(null);
        CapsuleMember member = members.save(CapsuleMember.builder().capsule(capsule).user(invitee)
                .email(email).role(request.role()).build());
        if (invitee != null) notifications.create(invitee, capsule, NotificationType.INVITATION,
                "You were invited to capsule: " + capsule.getTitle());
        audit.log(capsule, capsule.getOwner(), "MEMBER_INVITED", email + " invited as " + request.role());
        return map(member);
    }

    @Override public List<Response> list(Long capsuleId) {
        lookup.capsule(capsuleId);
        return members.findByCapsuleIdOrderByInvitedAtAsc(capsuleId).stream().map(this::map).toList();
    }

    @Override public List<Response> pending(String email) {
        return members.findByEmailIgnoreCaseAndInvitationStatus(email, InvitationStatus.PENDING)
                .stream().map(this::map).toList();
    }

    @Override @Transactional
    public Response accept(Long memberId) {
        CapsuleMember member = pending(memberId);
        User user = users.findByEmailIgnoreCase(member.getEmail())
                .orElseThrow(() -> new BusinessException("Create a user profile with the invited email before accepting"));
        member.setUser(user);
        member.setInvitationStatus(InvitationStatus.ACCEPTED);
        member.setRespondedAt(LocalDateTime.now());
        audit.log(member.getCapsule(), user, "INVITATION_ACCEPTED", user.getEmail() + " accepted invitation");
        return map(member);
    }

    @Override @Transactional
    public Response reject(Long memberId) {
        CapsuleMember member = pending(memberId);
        member.setInvitationStatus(InvitationStatus.REJECTED);
        member.setRespondedAt(LocalDateTime.now());
        audit.log(member.getCapsule(), member.getUser(), "INVITATION_REJECTED", member.getEmail() + " rejected invitation");
        return map(member);
    }

    @Override @Transactional
    public Response updateRole(Long capsuleId, Long memberId, RoleRequest request) {
        editable(capsuleId);
        if (request.role() == MemberRole.OWNER) throw new BusinessException("OWNER role cannot be assigned");
        CapsuleMember member = member(capsuleId, memberId);
        if (member.getRole() == MemberRole.OWNER) throw new BusinessException("Owner role cannot be changed");
        member.setRole(request.role());
        return map(member);
    }

    @Override @Transactional
    public void remove(Long capsuleId, Long memberId) {
        Capsule capsule = editable(capsuleId);
        CapsuleMember member = member(capsuleId, memberId);
        if (member.getRole() == MemberRole.OWNER) throw new BusinessException("Owner cannot be removed");
        members.delete(member);
        audit.log(capsule, capsule.getOwner(), "MEMBER_REMOVED", member.getEmail() + " removed");
    }

    @Override @Transactional
    public void leave(Long capsuleId, Long userId) {
        Capsule capsule = lookup.capsule(capsuleId);
        User user = lookup.user(userId);
        if (capsule.getOwner().getId().equals(userId)) throw new BusinessException("Owner cannot leave their own capsule");
        CapsuleMember member = members.findByCapsuleIdAndUserIdAndInvitationStatus(capsuleId, userId, InvitationStatus.ACCEPTED)
                .orElseThrow(() -> new ResourceNotFoundException("Accepted membership not found"));
        members.delete(member);
        audit.log(capsule, user, "MEMBER_LEFT", user.getEmail() + " left capsule");
    }

    private Capsule editable(Long id) {
        Capsule capsule = lookup.capsule(id);
        if (capsule.getStatus() != CapsuleStatus.DRAFT) throw new BusinessException("Only a DRAFT capsule can be modified");
        return capsule;
    }

    private CapsuleMember pending(Long id) {
        CapsuleMember member = members.findById(id).orElseThrow(() -> new ResourceNotFoundException("Invitation not found"));
        if (member.getInvitationStatus() != InvitationStatus.PENDING) throw new BusinessException("Invitation is no longer pending");
        return member;
    }

    private CapsuleMember member(Long capsuleId, Long id) {
        CapsuleMember member = members.findById(id).orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        if (!member.getCapsule().getId().equals(capsuleId)) throw new ResourceNotFoundException("Member not found in this capsule");
        return member;
    }

    private Response map(CapsuleMember member) {
        return new Response(member.getId(), member.getCapsule().getId(),
                member.getUser() == null ? null : member.getUser().getId(), member.getEmail(), member.getRole(),
                member.getInvitationStatus(), member.getInvitedAt(), member.getRespondedAt());
    }
}
