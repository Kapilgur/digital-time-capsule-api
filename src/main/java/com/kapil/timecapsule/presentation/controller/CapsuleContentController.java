package com.kapil.timecapsule.presentation.controller;

import com.kapil.timecapsule.business.dto.ContentDtos.*;
import com.kapil.timecapsule.business.service.ContentService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/capsules/{capsuleId}/contents")
public class CapsuleContentController {
    private final ContentService contents;
    public CapsuleContentController(ContentService contents) { this.contents = contents; }

    @PostMapping public ResponseEntity<Response> add(@PathVariable Long capsuleId, @Valid @RequestBody CreateRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(contents.add(capsuleId, request)); }
    @GetMapping public List<Response> list(@PathVariable Long capsuleId) { return contents.list(capsuleId); }
    @GetMapping("/{id}") public Response get(@PathVariable Long capsuleId, @PathVariable Long id) { return contents.get(capsuleId, id); }
    @PutMapping("/{id}") public Response update(@PathVariable Long capsuleId, @PathVariable Long id, @Valid @RequestBody UpdateRequest request) { return contents.update(capsuleId, id, request); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long capsuleId, @PathVariable Long id) { contents.delete(capsuleId, id); return ResponseEntity.noContent().build(); }
    @PostMapping("/{id}/hide") public Response hide(@PathVariable Long capsuleId, @PathVariable Long id) { return contents.hide(capsuleId, id); }
    @PostMapping("/{id}/restore") public Response restore(@PathVariable Long capsuleId, @PathVariable Long id) { return contents.restore(capsuleId, id); }
}
