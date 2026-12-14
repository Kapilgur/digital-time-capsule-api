package com.kapil.timecapsule.business.service;

import com.kapil.timecapsule.business.dto.NotificationDtos.Response;
import com.kapil.timecapsule.business.dto.NotificationDtos.Summary;
import java.util.List;

public interface NotificationService {
    List<Response> all(Long userId);
    List<Response> unread(Long userId);
    Summary summary(Long userId);
    Response markRead(Long userId, Long notificationId);
    int markAllRead(Long userId);
    void delete(Long userId, Long notificationId);
    int clearRead(Long userId);
}
