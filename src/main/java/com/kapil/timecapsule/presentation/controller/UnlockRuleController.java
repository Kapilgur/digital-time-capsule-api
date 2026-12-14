package com.kapil.timecapsule.presentation.controller;

import com.kapil.timecapsule.business.dto.RuleDtos.*;
import com.kapil.timecapsule.business.service.UnlockRuleService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/capsules/{capsuleId}/rules")
public class UnlockRuleController {
    private final UnlockRuleService rules;
    public UnlockRuleController(UnlockRuleService rules) { this.rules = rules; }

    @PostMapping public ResponseEntity<Response> create(@PathVariable Long capsuleId, @Valid @RequestBody Request request) { return ResponseEntity.status(HttpStatus.CREATED).body(rules.create(capsuleId, request)); }
    @GetMapping public List<Response> list(@PathVariable Long capsuleId) { return rules.list(capsuleId); }
    @GetMapping("/{id}") public Response get(@PathVariable Long capsuleId, @PathVariable Long id) { return rules.get(capsuleId, id); }
    @PutMapping("/{id}") public Response update(@PathVariable Long capsuleId, @PathVariable Long id, @Valid @RequestBody Request request) { return rules.update(capsuleId, id, request); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long capsuleId, @PathVariable Long id) { rules.delete(capsuleId, id); return ResponseEntity.noContent().build(); }
    @PostMapping("/{id}/approve") public Response approve(@PathVariable Long capsuleId, @PathVariable Long id, @RequestParam Long userId) { return rules.approve(capsuleId, id, userId); }
    @PostMapping("/{id}/manual") public Response setManual(@PathVariable Long capsuleId, @PathVariable Long id, @RequestParam(defaultValue = "true") boolean satisfied) { return rules.setManual(capsuleId, id, satisfied); }
    @PostMapping("/evaluate") public EvaluationResponse evaluate(@PathVariable Long capsuleId) { return rules.evaluate(capsuleId); }
}
