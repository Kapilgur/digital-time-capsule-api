package com.kapil.timecapsule.business.service.impl;

import com.kapil.timecapsule.business.dto.RuleDtos.*;
import com.kapil.timecapsule.business.exception.*;
import com.kapil.timecapsule.business.service.*;
import com.kapil.timecapsule.data.entity.*;
import com.kapil.timecapsule.data.entity.Enums.*;
import com.kapil.timecapsule.data.repository.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class UnlockRuleServiceImpl implements UnlockRuleService {
    private final UnlockRuleRepository rules;
    private final UnlockApprovalRepository approvals;
    private final CapsuleContentRepository contents;
    private final CapsuleRepository capsules;
    private final CapsuleMemberRepository members;
    private final LookupService lookup;
    private final NotificationPublisher notifications;
    private final AuditService audit;

    public UnlockRuleServiceImpl(UnlockRuleRepository rules, UnlockApprovalRepository approvals,
                                 CapsuleContentRepository contents, CapsuleRepository capsules,
                                 CapsuleMemberRepository members, LookupService lookup,
                                 NotificationPublisher notifications, AuditService audit) {
        this.rules = rules;
        this.approvals = approvals;
        this.contents = contents;
        this.capsules = capsules;
        this.members = members;
        this.lookup = lookup;
        this.notifications = notifications;
        this.audit = audit;
    }

    @Override @Transactional
    public Response create(Long capsuleId, Request request) {
        Capsule capsule = editable(capsuleId);
        validate(request);
        UnlockRule rule = rules.save(UnlockRule.builder().capsule(capsule).ruleType(request.ruleType())
                .unlockAt(request.unlockAt()).requiredApprovals(request.requiredApprovals())
                .requiredContentCount(request.requiredContentCount())
                .manuallySatisfied(Boolean.TRUE.equals(request.manuallySatisfied())).build());
        audit.log(capsule, capsule.getOwner(), "RULE_CREATED", request.ruleType() + " unlock rule added");
        return map(rule);
    }

    @Override public List<Response> list(Long capsuleId) {
        lookup.capsule(capsuleId);
        return rules.findByCapsuleIdOrderByCreatedAtAsc(capsuleId).stream().map(this::map).toList();
    }

    @Override public Response get(Long capsuleId, Long id) {
        lookup.capsule(capsuleId);
        return map(rule(capsuleId, id));
    }

    @Override @Transactional
    public Response update(Long capsuleId, Long id, Request request) {
        Capsule capsule = editable(capsuleId);
        validate(request);
        UnlockRule rule = rule(capsuleId, id);
        approvals.deleteByRuleId(id);
        rule.setRuleType(request.ruleType());
        rule.setUnlockAt(request.unlockAt());
        rule.setRequiredApprovals(request.requiredApprovals());
        rule.setRequiredContentCount(request.requiredContentCount());
        rule.setManuallySatisfied(Boolean.TRUE.equals(request.manuallySatisfied()));
        audit.log(capsule, capsule.getOwner(), "RULE_UPDATED", "Rule #" + id + " updated");
        return map(rule);
    }

    @Override @Transactional
    public void delete(Long capsuleId, Long id) {
        Capsule capsule = editable(capsuleId);
        UnlockRule rule = rule(capsuleId, id);
        approvals.deleteByRuleId(id);
        rules.delete(rule);
        audit.log(capsule, capsule.getOwner(), "RULE_DELETED", rule.getRuleType() + " unlock rule deleted");
    }

    @Override @Transactional
    public Response approve(Long capsuleId, Long id, Long userId) {
        Capsule capsule = lookup.capsule(capsuleId);
        User user = lookup.user(userId);
        if (capsule.getStatus() != CapsuleStatus.LOCKED)
            throw new BusinessException("Approvals can be submitted only while the capsule is LOCKED");
        UnlockRule rule = rule(capsuleId, id);
        if (rule.getRuleType() != RuleType.MEMBER_APPROVAL)
            throw new BusinessException("This is not a MEMBER_APPROVAL rule");
        if (approvals.existsByRuleIdAndUserId(id, userId)) throw new BusinessException("User already approved this rule");
        approvals.save(UnlockApproval.builder().rule(rule).user(user).build());
        audit.log(capsule, user, "RULE_APPROVED", user.getEmail() + " approved rule #" + id);
        Response response = map(rule);
        evaluateAndUnlock(capsule);
        return response;
    }

    @Override @Transactional
    public Response setManual(Long capsuleId, Long id, boolean satisfied) {
        Capsule capsule = lookup.capsule(capsuleId);
        UnlockRule rule = rule(capsuleId, id);
        if (rule.getRuleType() != RuleType.MANUAL) throw new BusinessException("This is not a MANUAL rule");
        rule.setManuallySatisfied(satisfied);
        audit.log(capsule, capsule.getOwner(), "MANUAL_RULE_UPDATED", "Manual rule set to " + satisfied);
        evaluateAndUnlock(capsule);
        return map(rule);
    }

    @Override @Transactional
    public EvaluationResponse evaluate(Long capsuleId) {
        return evaluateAndUnlock(lookup.capsule(capsuleId));
    }

    @Scheduled(fixedDelayString = "${app.unlock-scan-ms:60000}")
    @Transactional
    public void scanLocked() {
        capsules.findByStatus(CapsuleStatus.LOCKED).forEach(this::evaluateAndUnlock);
    }

    private EvaluationResponse evaluateAndUnlock(Capsule capsule) {
        List<UnlockRule> list = rules.findByCapsuleIdOrderByCreatedAtAsc(capsule.getId());
        int satisfiedRules = (int) list.stream().filter(this::satisfied).count();
        boolean all = !list.isEmpty() && satisfiedRules == list.size();
        if (all && capsule.getStatus() == CapsuleStatus.LOCKED) {
            capsule.setStatus(CapsuleStatus.UNLOCKED);
            capsule.setUnlockedAt(LocalDateTime.now());
            audit.log(capsule, capsule.getOwner(), "CAPSULE_UNLOCKED", "All unlock rules satisfied");
            notifyMembers(capsule);
        }
        return new EvaluationResponse(capsule.getId(), all, list.size(), satisfiedRules, capsule.getStatus().name());
    }

    private void notifyMembers(Capsule capsule) {
        Set<Long> sent = new HashSet<>();
        sent.add(capsule.getOwner().getId());
        notifications.create(capsule.getOwner(), capsule, NotificationType.CAPSULE_UNLOCKED,
                "Capsule unlocked: " + capsule.getTitle());
        for (CapsuleMember member : members.findByCapsuleIdOrderByInvitedAtAsc(capsule.getId())) {
            if (member.getUser() != null && member.getInvitationStatus() == InvitationStatus.ACCEPTED
                    && sent.add(member.getUser().getId())) {
                notifications.create(member.getUser(), capsule, NotificationType.CAPSULE_UNLOCKED,
                        "Capsule unlocked: " + capsule.getTitle());
            }
        }
    }

    private boolean satisfied(UnlockRule rule) {
        return switch (rule.getRuleType()) {
            case DATE -> rule.getUnlockAt() != null && !LocalDateTime.now().isBefore(rule.getUnlockAt());
            case MEMBER_APPROVAL -> rule.getRequiredApprovals() != null
                    && approvals.countByRuleId(rule.getId()) >= rule.getRequiredApprovals();
            case CONTENT_COUNT -> rule.getRequiredContentCount() != null
                    && contents.countByCapsuleIdAndHiddenFalse(rule.getCapsule().getId()) >= rule.getRequiredContentCount();
            case MANUAL -> rule.isManuallySatisfied();
        };
    }

    private Response map(UnlockRule rule) {
        long approvalCount = approvals.countByRuleId(rule.getId());
        return new Response(rule.getId(), rule.getCapsule().getId(), rule.getRuleType(), rule.getUnlockAt(),
                rule.getRequiredApprovals(), rule.getRequiredContentCount(), rule.isManuallySatisfied(),
                approvalCount, satisfied(rule), rule.getCreatedAt());
    }

    private UnlockRule rule(Long capsuleId, Long id) {
        UnlockRule rule = rules.findById(id).orElseThrow(() -> new ResourceNotFoundException("Unlock rule not found"));
        if (!rule.getCapsule().getId().equals(capsuleId)) throw new ResourceNotFoundException("Unlock rule not found in this capsule");
        return rule;
    }

    private Capsule editable(Long id) {
        Capsule capsule = lookup.capsule(id);
        if (capsule.getStatus() != CapsuleStatus.DRAFT) throw new BusinessException("Only a DRAFT capsule can be modified");
        return capsule;
    }

    private void validate(Request request) {
        switch (request.ruleType()) {
            case DATE -> {
                if (request.unlockAt() == null || !request.unlockAt().isAfter(LocalDateTime.now()))
                    throw new BusinessException("DATE rule requires a future unlockAt");
            }
            case MEMBER_APPROVAL -> {
                if (request.requiredApprovals() == null || request.requiredApprovals() < 1)
                    throw new BusinessException("MEMBER_APPROVAL rule requires requiredApprovals >= 1");
            }
            case CONTENT_COUNT -> {
                if (request.requiredContentCount() == null || request.requiredContentCount() < 1)
                    throw new BusinessException("CONTENT_COUNT rule requires requiredContentCount >= 1");
            }
            case MANUAL -> { }
        }
    }
}
