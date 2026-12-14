package com.kapil.timecapsule.business.service;

import com.kapil.timecapsule.business.dto.CapsuleDtos.*;
import java.util.List;

public interface CapsuleService {
    Response create(CreateRequest request);
    List<Response> list();
    Response get(Long id);
    Response update(Long id, UpdateRequest request);
    Response lock(Long id);
    Response archive(Long id);
    Response reopenDraft(Long id);
    void delete(Long id);
    List<AuditResponse> audit(Long id);
}
