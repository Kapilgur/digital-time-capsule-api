package com.kapil.timecapsule.business.dto;
import com.kapil.timecapsule.data.entity.Enums.NotificationType;
import java.time.LocalDateTime;
public final class NotificationDtos {
 private NotificationDtos(){}
 public record Response(Long id,Long capsuleId,NotificationType type,String message,boolean read,LocalDateTime createdAt){}
 public record Summary(long total,long unread){}
}
