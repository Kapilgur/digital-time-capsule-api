package com.kapil.timecapsule.business.service.impl;

import com.kapil.timecapsule.business.dto.NotificationDtos.*;
import com.kapil.timecapsule.business.exception.ResourceNotFoundException;
import com.kapil.timecapsule.business.service.*;
import com.kapil.timecapsule.data.entity.*;
import com.kapil.timecapsule.data.entity.Enums.NotificationType;
import com.kapil.timecapsule.data.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class NotificationServiceImpl implements NotificationService, NotificationPublisher {
    private final NotificationRepository notifications;
    private final LookupService lookup;

    public NotificationServiceImpl(NotificationRepository notifications, LookupService lookup) {
        this.notifications = notifications;
        this.lookup = lookup;
    }

    @Override @Transactional
    public void create(User user, Capsule capsule, NotificationType type, String message) {
        notifications.save(Notification.builder().user(user).capsule(capsule).type(type).message(message).build());
    }

    @Override public List<Response> all(Long userId) {
        lookup.user(userId);
        return notifications.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::map).toList();
    }

    @Override public List<Response> unread(Long userId) {
        lookup.user(userId);
        return notifications.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId).stream().map(this::map).toList();
    }

    @Override public Summary summary(Long userId) {
        lookup.user(userId);
        return new Summary(notifications.findByUserIdOrderByCreatedAtDesc(userId).size(),
                notifications.countByUserIdAndReadFalse(userId));
    }

    @Override @Transactional
    public Response markRead(Long userId, Long notificationId) {
        Notification notification = notification(userId, notificationId);
        notification.setRead(true);
        return map(notification);
    }

    @Override @Transactional
    public int markAllRead(Long userId) {
        lookup.user(userId);
        List<Notification> list = notifications.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId);
        list.forEach(notification -> notification.setRead(true));
        return list.size();
    }

    @Override @Transactional
    public void delete(Long userId, Long notificationId) {
        notifications.delete(notification(userId, notificationId));
    }

    @Override @Transactional
    public int clearRead(Long userId) {
        lookup.user(userId);
        List<Notification> list = notifications.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .filter(Notification::isRead).toList();
        notifications.deleteAll(list);
        return list.size();
    }

    private Notification notification(Long userId, Long id) {
        Notification notification = notifications.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getUser().getId().equals(userId))
            throw new ResourceNotFoundException("Notification not found for this user");
        return notification;
    }

    private Response map(Notification notification) {
        return new Response(notification.getId(), notification.getCapsule() == null ? null : notification.getCapsule().getId(),
                notification.getType(), notification.getMessage(), notification.isRead(), notification.getCreatedAt());
    }
}
