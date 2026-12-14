package com.kapil.timecapsule.data.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import static com.kapil.timecapsule.data.entity.Enums.NotificationType;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="notifications", indexes=@Index(name="idx_notification_user_read", columnList="user_id,is_read"))
public class Notification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="user_id", nullable=false) private User user;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="capsule_id") private Capsule capsule;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=30) private NotificationType type;
    @Column(nullable=false, length=500) private String message;
    @Column(name="is_read", nullable=false) @Builder.Default private boolean read=false;
    @Column(nullable=false, updatable=false) @Builder.Default private LocalDateTime createdAt=LocalDateTime.now();
}
