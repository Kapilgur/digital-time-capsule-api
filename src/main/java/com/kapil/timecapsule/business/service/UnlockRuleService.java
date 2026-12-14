package com.kapil.timecapsule.business.service;

import com.kapil.timecapsule.business.dto.RuleDtos.*;
import java.util.List;

public interface UnlockRuleService {
    Response create(Long capsuleId, Request request);
    List<Response> list(Long capsuleId);
    Response get(Long capsuleId, Long id);
    Response update(Long capsuleId, Long id, Request request);
    void delete(Long capsuleId, Long id);
    Response approve(Long capsuleId, Long id, Long userId);
    Response setManual(Long capsuleId, Long id, boolean satisfied);
    EvaluationResponse evaluate(Long capsuleId);
}
