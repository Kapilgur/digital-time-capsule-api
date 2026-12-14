package com.kapil.timecapsule.presentation.controller;

import com.kapil.timecapsule.business.dto.NotificationDtos.*;
import com.kapil.timecapsule.business.service.NotificationService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/users/{userId}/notifications")
public class NotificationController {
    private final NotificationService notifications;
    public NotificationController(NotificationService notifications) { this.notifications = notifications; }

    @GetMapping public List<Response> list(@PathVariable Long userId) { return notifications.all(userId); }
    @GetMapping("/unread") public List<Response> unread(@PathVariable Long userId) { return notifications.unread(userId); }
    @GetMapping("/summary") public Summary summary(@PathVariable Long userId) { return notifications.summary(userId); }
    @PostMapping("/{id}/read") public Response markRead(@PathVariable Long userId, @PathVariable Long id) { return notifications.markRead(userId, id); }
    @PostMapping("/read-all") public Map<String, Integer> markAllRead(@PathVariable Long userId) { return Map.of("updated", notifications.markAllRead(userId)); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long userId, @PathVariable Long id) { notifications.delete(userId, id); return ResponseEntity.noContent().build(); }
    @DeleteMapping("/read") public Map<String, Integer> clearRead(@PathVariable Long userId) { return Map.of("deleted", notifications.clearRead(userId)); }
}
