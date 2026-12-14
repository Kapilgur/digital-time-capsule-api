package com.kapil.timecapsule.business.service;

import com.kapil.timecapsule.business.dto.ContentDtos.*;
import java.util.List;

public interface ContentService {
    Response add(Long capsuleId, CreateRequest request);
    List<Response> list(Long capsuleId);
    Response get(Long capsuleId, Long id);
    Response update(Long capsuleId, Long id, UpdateRequest request);
    void delete(Long capsuleId, Long id);
    Response hide(Long capsuleId, Long id);
    Response restore(Long capsuleId, Long id);
}
