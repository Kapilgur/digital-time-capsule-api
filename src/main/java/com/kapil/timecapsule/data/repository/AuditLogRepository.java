package com.kapil.timecapsule.data.repository;
import com.kapil.timecapsule.data.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AuditLogRepository extends JpaRepository<AuditLog,Long>{ List<AuditLog> findByCapsuleIdOrderByCreatedAtDesc(Long capsuleId); void deleteByCapsuleId(Long capsuleId); }
