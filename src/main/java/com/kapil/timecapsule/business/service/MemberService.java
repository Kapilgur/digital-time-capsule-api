package com.kapil.timecapsule.business.service;

import com.kapil.timecapsule.business.dto.MemberDtos.*;
import java.util.List;

public interface MemberService {
    Response invite(Long capsuleId, InviteRequest request);
    List<Response> list(Long capsuleId);
    List<Response> pending(String email);
    Response accept(Long memberId);
    Response reject(Long memberId);
    Response updateRole(Long capsuleId, Long memberId, RoleRequest request);
    void remove(Long capsuleId, Long memberId);
    void leave(Long capsuleId, Long userId);
}
