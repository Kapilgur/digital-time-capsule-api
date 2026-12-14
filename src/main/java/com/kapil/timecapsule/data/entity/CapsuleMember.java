package com.kapil.timecapsule.data.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import static com.kapil.timecapsule.data.entity.Enums.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="capsule_members", uniqueConstraints=@UniqueConstraint(name="uk_capsule_member_email", columnNames={"capsule_id","email"}), indexes=@Index(name="idx_member_user", columnList="user_id"))
public class CapsuleMember {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="capsule_id", nullable=false) private Capsule capsule;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id") private User user;
    @Column(nullable=false, length=180) private String email;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private MemberRole role;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) @Builder.Default private InvitationStatus invitationStatus=InvitationStatus.PENDING;
    @Column(nullable=false, updatable=false) @Builder.Default private LocalDateTime invitedAt=LocalDateTime.now();
    private LocalDateTime respondedAt;
}
