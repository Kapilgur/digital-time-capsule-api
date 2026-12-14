package com.kapil.timecapsule.data.repository;
import com.kapil.timecapsule.data.entity.CapsuleMember;
import com.kapil.timecapsule.data.entity.Enums.InvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CapsuleMemberRepository extends JpaRepository<CapsuleMember,Long>{
 List<CapsuleMember> findByCapsuleIdOrderByInvitedAtAsc(Long capsuleId);
 Optional<CapsuleMember> findByCapsuleIdAndEmailIgnoreCase(Long capsuleId,String email);
 List<CapsuleMember> findByEmailIgnoreCaseAndInvitationStatus(String email, InvitationStatus status);
 Optional<CapsuleMember> findByCapsuleIdAndUserIdAndInvitationStatus(Long capsuleId,Long userId,InvitationStatus status);
 List<CapsuleMember> findByUserIdAndInvitationStatus(Long userId,InvitationStatus status);
}
