package com.kapil.timecapsule.presentation.controller;

import com.kapil.timecapsule.business.dto.CapsuleDtos.*;
import com.kapil.timecapsule.business.service.CapsuleService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/capsules")
public class CapsuleController {
    private final CapsuleService capsules;
    public CapsuleController(CapsuleService capsules) { this.capsules = capsules; }

    @PostMapping public ResponseEntity<Response> create(@Valid @RequestBody CreateRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(capsules.create(request)); }
    @GetMapping public List<Response> list() { return capsules.list(); }
    @GetMapping("/{id}") public Response get(@PathVariable Long id) { return capsules.get(id); }
    @PutMapping("/{id}") public Response update(@PathVariable Long id, @Valid @RequestBody UpdateRequest request) { return capsules.update(id, request); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { capsules.delete(id); return ResponseEntity.noContent().build(); }
    @PostMapping("/{id}/lock") public Response lock(@PathVariable Long id) { return capsules.lock(id); }
    @PostMapping("/{id}/reopen-draft") public Response reopenAsDraft(@PathVariable Long id) { return capsules.reopenDraft(id); }
    @PostMapping("/{id}/archive") public Response archive(@PathVariable Long id) { return capsules.archive(id); }
    @GetMapping("/{id}/audit") public List<AuditResponse> audit(@PathVariable Long id) { return capsules.audit(id); }
}
