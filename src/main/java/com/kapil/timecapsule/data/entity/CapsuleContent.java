package com.kapil.timecapsule.data.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import static com.kapil.timecapsule.data.entity.Enums.ContentType;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="capsule_contents", indexes=@Index(name="idx_content_capsule", columnList="capsule_id"))
public class CapsuleContent {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="capsule_id", nullable=false) private Capsule capsule;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="created_by", nullable=false) private User createdBy;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private ContentType type;
    @Column(nullable=false, length=160) private String title;
    @Lob @Column(nullable=false, columnDefinition="TEXT") private String body;
    @Column(nullable=false) @Builder.Default private boolean hidden=false;
    @Column(nullable=false, updatable=false) @Builder.Default private LocalDateTime createdAt=LocalDateTime.now();
    @Column(nullable=false) @Builder.Default private LocalDateTime updatedAt=LocalDateTime.now();
    @PreUpdate void preUpdate(){ updatedAt=LocalDateTime.now(); }
}
