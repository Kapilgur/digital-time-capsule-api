package com.kapil.timecapsule.presentation.controller;

import com.kapil.timecapsule.business.dto.UserDtos.*;
import com.kapil.timecapsule.business.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService users;
    public UserController(UserService users) { this.users = users; }

    @PostMapping public ResponseEntity<Response> create(@Valid @RequestBody Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(users.create(request));
    }
    @GetMapping public List<Response> list() { return users.list(); }
    @GetMapping("/{id}") public Response get(@PathVariable Long id) { return users.get(id); }
    @PutMapping("/{id}") public Response update(@PathVariable Long id, @Valid @RequestBody Request request) { return users.update(id, request); }
    @PatchMapping("/{id}/active") public Response setActive(@PathVariable Long id, @RequestParam boolean active) { return users.setActive(id, active); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { users.delete(id); return ResponseEntity.noContent().build(); }
}
