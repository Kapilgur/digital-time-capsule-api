package com.kapil.timecapsule.presentation.controller;

import com.kapil.timecapsule.business.dto.MemberDtos.*;
import com.kapil.timecapsule.business.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class MemberController {
    private final MemberService members;
    public MemberController(MemberService members) { this.members = members; }

    @PostMapping("/capsules/{capsuleId}/members") public ResponseEntity<Response> invite(@PathVariable Long capsuleId, @Valid @RequestBody InviteRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(members.invite(capsuleId, request)); }
    @GetMapping("/capsules/{capsuleId}/members") public List<Response> list(@PathVariable Long capsuleId) { return members.list(capsuleId); }
    @GetMapping("/invitations/pending") public List<Response> pending(@RequestParam String email) { return members.pending(email); }
    @PostMapping("/invitations/{id}/accept") public Response accept(@PathVariable Long id) { return members.accept(id); }
    @PostMapping("/invitations/{id}/reject") public Response reject(@PathVariable Long id) { return members.reject(id); }
    @PatchMapping("/capsules/{capsuleId}/members/{id}/role") public Response updateRole(@PathVariable Long capsuleId, @PathVariable Long id, @Valid @RequestBody RoleRequest request) { return members.updateRole(capsuleId, id, request); }
    @DeleteMapping("/capsules/{capsuleId}/members/{id}") public ResponseEntity<Void> remove(@PathVariable Long capsuleId, @PathVariable Long id) { members.remove(capsuleId, id); return ResponseEntity.noContent().build(); }
    @PostMapping("/capsules/{capsuleId}/members/{userId}/leave") public ResponseEntity<Void> leave(@PathVariable Long capsuleId, @PathVariable Long userId) { members.leave(capsuleId, userId); return ResponseEntity.noContent().build(); }
}
