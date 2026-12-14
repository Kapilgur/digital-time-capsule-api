package com.kapil.timecapsule.data.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import static com.kapil.timecapsule.data.entity.Enums.RuleType;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="unlock_rules", indexes=@Index(name="idx_rule_capsule", columnList="capsule_id"))
public class UnlockRule {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="capsule_id", nullable=false) private Capsule capsule;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=30) private RuleType ruleType;
    private LocalDateTime unlockAt;
    private Integer requiredApprovals;
    private Integer requiredContentCount;
    @Column(nullable=false) @Builder.Default private boolean manuallySatisfied=false;
    @Column(nullable=false, updatable=false) @Builder.Default private LocalDateTime createdAt=LocalDateTime.now();
}
