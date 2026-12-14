package com.kapil.timecapsule.business.service;

import com.kapil.timecapsule.data.entity.Capsule;
import com.kapil.timecapsule.data.entity.Enums.NotificationType;
import com.kapil.timecapsule.data.entity.User;

/** Internal business port used by workflows that produce notifications. */
public interface NotificationPublisher {
    void create(User user, Capsule capsule, NotificationType type, String message);
}
