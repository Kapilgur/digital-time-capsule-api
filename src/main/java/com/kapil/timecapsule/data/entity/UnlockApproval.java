package com.kapil.timecapsule.data.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="unlock_approvals", uniqueConstraints=@UniqueConstraint(name="uk_rule_user_approval", columnNames={"rule_id","user_id"}))
public class UnlockApproval {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="rule_id", nullable=false) private UnlockRule rule;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="user_id", nullable=false) private User user;
    @Column(nullable=false, updatable=false) @Builder.Default private LocalDateTime approvedAt=LocalDateTime.now();
}
