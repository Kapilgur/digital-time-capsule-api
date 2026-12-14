package com.kapil.timecapsule.data.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import static com.kapil.timecapsule.data.entity.Enums.CapsuleStatus;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="capsules", indexes={@Index(name="idx_capsule_owner", columnList="owner_id"),@Index(name="idx_capsule_status", columnList="status")})
public class Capsule {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, length=160) private String title;
    @Column(length=2000) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) @Builder.Default private CapsuleStatus status = CapsuleStatus.DRAFT;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="owner_id", nullable=false) private User owner;
    @Version private Long version;
    @Column(nullable=false, updatable=false) @Builder.Default private LocalDateTime createdAt = LocalDateTime.now();
    @Column(nullable=false) @Builder.Default private LocalDateTime updatedAt = LocalDateTime.now();
    private LocalDateTime lockedAt;
    private LocalDateTime unlockedAt;
    @PreUpdate void preUpdate(){ updatedAt=LocalDateTime.now(); }
}
