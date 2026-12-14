package com.kapil.timecapsule.data.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="audit_logs", indexes=@Index(name="idx_audit_capsule", columnList="capsule_id"))
public class AuditLog {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="capsule_id") private Capsule capsule;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id") private User user;
    @Column(nullable=false, length=80) private String action;
    @Column(length=1000) private String details;
    @Column(nullable=false, updatable=false) @Builder.Default private LocalDateTime createdAt=LocalDateTime.now();
}
