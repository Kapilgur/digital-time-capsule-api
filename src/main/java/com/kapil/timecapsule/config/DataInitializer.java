package com.kapil.timecapsule.config;

import com.kapil.timecapsule.data.entity.*;
import com.kapil.timecapsule.data.entity.Enums.*;
import com.kapil.timecapsule.data.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepository users;
    private final CapsuleRepository capsules;
    private final CapsuleMemberRepository members;
    private final CapsuleContentRepository contents;
    private final UnlockRuleRepository rules;
    private final boolean enabled;

    public DataInitializer(UserRepository users, CapsuleRepository capsules, CapsuleMemberRepository members,
                           CapsuleContentRepository contents, UnlockRuleRepository rules,
                           @Value("${app.seed-demo-data:true}") boolean enabled) {
        this.users = users;
        this.capsules = capsules;
        this.members = members;
        this.contents = contents;
        this.rules = rules;
        this.enabled = enabled;
    }

    @Override @Transactional
    public void run(String... args) {
        if (!enabled || users.existsByEmailIgnoreCase("demo@example.com")) return;
        User owner = users.save(User.builder().name("Demo Owner").email("demo@example.com").build());
        User friend = users.save(User.builder().name("Demo Friend").email("friend@example.com").build());
        Capsule capsule = capsules.save(Capsule.builder().title("My 2027 Developer Predictions")
                .description("A seeded capsule for local API exploration.").owner(owner).build());
        members.save(CapsuleMember.builder().capsule(capsule).user(owner).email(owner.getEmail())
                .role(MemberRole.OWNER).invitationStatus(InvitationStatus.ACCEPTED)
                .respondedAt(LocalDateTime.now()).build());
        members.save(CapsuleMember.builder().capsule(capsule).user(friend).email(friend.getEmail())
                .role(MemberRole.VIEWER).invitationStatus(InvitationStatus.ACCEPTED)
                .respondedAt(LocalDateTime.now()).build());
        contents.save(CapsuleContent.builder().capsule(capsule).createdBy(owner).type(ContentType.PREDICTION)
                .title("AI agents").body("AI agents will automate more repetitive backend work.").build());
        rules.save(UnlockRule.builder().capsule(capsule).ruleType(RuleType.DATE)
                .unlockAt(LocalDateTime.now().plusDays(30)).build());
    }
}
