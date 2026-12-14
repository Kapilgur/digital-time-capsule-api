package com.kapil.timecapsule.business.service;

import com.kapil.timecapsule.business.dto.UserDtos.Request;
import com.kapil.timecapsule.business.dto.UserDtos.Response;
import java.util.List;

/** Public profile-management operations; no authentication or credentials are involved. */
public interface UserService {
    Response create(Request request);
    List<Response> list();
    Response get(Long id);
    Response update(Long id, Request request);
    Response setActive(Long id, boolean active);
    void delete(Long id);
}
