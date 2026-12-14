package com.kapil.timecapsule.business.service.impl;

import com.kapil.timecapsule.business.dto.CapsuleDtos.*;
import com.kapil.timecapsule.business.exception.BusinessException;
import com.kapil.timecapsule.business.service.CapsuleService;
import com.kapil.timecapsule.data.entity.*;
import com.kapil.timecapsule.data.entity.Enums.*;
import com.kapil.timecapsule.data.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CapsuleServiceImpl implements CapsuleService {
    private final CapsuleRepository capsules;
    private final CapsuleContentRepository contents;
    private final CapsuleMemberRepository members;
    private final UnlockRuleRepository rules;
    private final UnlockApprovalRepository approvals;
    private final NotificationRepository notifications;
    private final AuditLogRepository logs;
    private final LookupService lookup;
    private final AuditService audit;

    public CapsuleServiceImpl(
            CapsuleRepository capsules,
            CapsuleContentRepository contents,
            CapsuleMemberRepository members,
            UnlockRuleRepository rules,
            UnlockApprovalRepository approvals,
            NotificationRepository notifications,
            AuditLogRepository logs,
            LookupService lookup,
            AuditService audit) {
        this.capsules = capsules;
        this.contents = contents;
        this.members = members;
        this.rules = rules;
        this.approvals = approvals;
        this.notifications = notifications;
        this.logs = logs;
        this.lookup = lookup;
        this.audit = audit;
    }

    @Override @Transactional
    public Response create(CreateRequest request) {
        User owner = lookup.user(request.ownerId());
        Capsule capsule = capsules.save(Capsule.builder()
                .title(request.title().trim())
                .description(request.description())
                .owner(owner)
                .build());
        members.save(CapsuleMember.builder()
                .capsule(capsule)
                .user(owner)
                .email(owner.getEmail())
                .role(MemberRole.OWNER)
                .invitationStatus(InvitationStatus.ACCEPTED)
                .respondedAt(LocalDateTime.now())
                .build());
        audit.log(capsule, owner, "CAPSULE_CREATED", "Capsule created");
        return map(capsule);
    }

    @Override public List<Response> list() {
        return capsules.findAll().stream().map(this::map).toList();
    }

    @Override public Response get(Long id) { return map(lookup.capsule(id)); }

    @Override @Transactional
    public Response update(Long id, UpdateRequest request) {
        Capsule capsule = editable(id);
        capsule.setTitle(request.title().trim());
        capsule.setDescription(request.description());
        audit.log(capsule, capsule.getOwner(), "CAPSULE_UPDATED", "Metadata updated");
        return map(capsule);
    }

    @Override @Transactional
    public Response lock(Long id) {
        Capsule capsule = editable(id);
        if (rules.countByCapsuleId(id) == 0) throw new BusinessException("Add at least one unlock rule before locking");
        capsule.setStatus(CapsuleStatus.LOCKED);
        capsule.setLockedAt(LocalDateTime.now());
        audit.log(capsule, capsule.getOwner(), "CAPSULE_LOCKED", "Capsule locked");
        return map(capsule);
    }

    @Override @Transactional
    public Response archive(Long id) {
        Capsule capsule = lookup.capsule(id);
        if (capsule.getStatus() != CapsuleStatus.UNLOCKED) throw new BusinessException("Only an UNLOCKED capsule can be archived");
        capsule.setStatus(CapsuleStatus.ARCHIVED);
        audit.log(capsule, capsule.getOwner(), "CAPSULE_ARCHIVED", "Capsule archived");
        return map(capsule);
    }

    @Override @Transactional
    public Response reopenDraft(Long id) {
        Capsule capsule = lookup.capsule(id);
        if (capsule.getStatus() != CapsuleStatus.LOCKED) throw new BusinessException("Only a LOCKED capsule can be returned to draft");
        capsule.setStatus(CapsuleStatus.DRAFT);
        capsule.setLockedAt(null);
        audit.log(capsule, capsule.getOwner(), "CAPSULE_REOPENED", "Capsule returned to draft");
        return map(capsule);
    }

    @Override @Transactional
    public void delete(Long id) {
        Capsule capsule = editable(id);
        rules.findByCapsuleIdOrderByCreatedAtAsc(id).forEach(rule -> approvals.deleteByRuleId(rule.getId()));
        notifications.deleteByCapsuleId(id);
        logs.deleteByCapsuleId(id);
        contents.deleteAll(contents.findByCapsuleIdOrderByCreatedAtAsc(id));
        members.deleteAll(members.findByCapsuleIdOrderByInvitedAtAsc(id));
        rules.deleteAll(rules.findByCapsuleIdOrderByCreatedAtAsc(id));
        capsules.delete(capsule);
    }

    @Override public List<AuditResponse> audit(Long id) {
        lookup.capsule(id);
        return logs.findByCapsuleIdOrderByCreatedAtDesc(id).stream()
                .map(entry -> new AuditResponse(entry.getId(), entry.getAction(), entry.getDetails(),
                        entry.getUser() == null ? null : entry.getUser().getEmail(), entry.getCreatedAt()))
                .toList();
    }

    private Capsule editable(Long id) {
        Capsule capsule = lookup.capsule(id);
        if (capsule.getStatus() != CapsuleStatus.DRAFT) throw new BusinessException("Only a DRAFT capsule can be modified");
        return capsule;
    }

    private Response map(Capsule capsule) {
        return new Response(capsule.getId(), capsule.getTitle(), capsule.getDescription(), capsule.getStatus(),
                UserMapper.summary(capsule.getOwner()), capsule.getCreatedAt(), capsule.getUpdatedAt(),
                capsule.getLockedAt(), capsule.getUnlockedAt());
    }
}
