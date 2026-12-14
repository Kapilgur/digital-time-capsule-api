package com.kapil.timecapsule.business.service.impl;
import com.kapil.timecapsule.data.entity.*;
import com.kapil.timecapsule.data.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
@Service
public class AuditService {private final AuditLogRepository logs;public AuditService(AuditLogRepository logs){this.logs=logs;}public void log(Capsule c,User u,String action,String details){logs.save(AuditLog.builder().capsule(c).user(u).action(action).details(details).build());}}
