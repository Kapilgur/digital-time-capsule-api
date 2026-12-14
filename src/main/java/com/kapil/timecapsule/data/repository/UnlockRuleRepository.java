package com.kapil.timecapsule.data.repository;
import com.kapil.timecapsule.data.entity.UnlockRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface UnlockRuleRepository extends JpaRepository<UnlockRule,Long>{ List<UnlockRule> findByCapsuleIdOrderByCreatedAtAsc(Long capsuleId); long countByCapsuleId(Long capsuleId); }
