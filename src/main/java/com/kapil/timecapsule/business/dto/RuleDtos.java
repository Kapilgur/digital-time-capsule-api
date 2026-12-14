package com.kapil.timecapsule.business.dto;
import com.kapil.timecapsule.data.entity.Enums.RuleType;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
public final class RuleDtos {
 private RuleDtos(){}
 public record Request(@NotNull RuleType ruleType,LocalDateTime unlockAt,@Min(1) Integer requiredApprovals,@Min(1) Integer requiredContentCount,Boolean manuallySatisfied){}
 public record Response(Long id,Long capsuleId,RuleType ruleType,LocalDateTime unlockAt,Integer requiredApprovals,Integer requiredContentCount,boolean manuallySatisfied,long approvalCount,boolean satisfied,LocalDateTime createdAt){}
 public record EvaluationResponse(Long capsuleId,boolean allRulesSatisfied,int totalRules,int satisfiedRules,String capsuleStatus){}
}
