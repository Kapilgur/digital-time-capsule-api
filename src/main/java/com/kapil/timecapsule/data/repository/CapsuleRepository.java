package com.kapil.timecapsule.data.repository;
import com.kapil.timecapsule.data.entity.Capsule;
import com.kapil.timecapsule.data.entity.Enums.CapsuleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CapsuleRepository extends JpaRepository<Capsule,Long>{ List<Capsule> findByOwnerIdOrderByCreatedAtDesc(Long ownerId); List<Capsule> findByStatus(CapsuleStatus status); }
