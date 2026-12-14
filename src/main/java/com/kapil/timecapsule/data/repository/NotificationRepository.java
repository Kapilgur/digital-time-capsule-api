package com.kapil.timecapsule.data.repository;
import com.kapil.timecapsule.data.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface NotificationRepository extends JpaRepository<Notification,Long>{ List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId); List<Notification> findByUserIdAndReadFalseOrderByCreatedAtDesc(Long userId); long countByUserIdAndReadFalse(Long userId); void deleteByCapsuleId(Long capsuleId); }
