package com.kapil.timecapsule.data.repository;
import com.kapil.timecapsule.data.entity.UnlockApproval;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UnlockApprovalRepository extends JpaRepository<UnlockApproval,Long>{ long countByRuleId(Long ruleId); boolean existsByRuleIdAndUserId(Long ruleId,Long userId); void deleteByRuleId(Long ruleId); }
