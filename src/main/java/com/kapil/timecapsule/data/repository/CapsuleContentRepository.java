package com.kapil.timecapsule.data.repository;
import com.kapil.timecapsule.data.entity.CapsuleContent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CapsuleContentRepository extends JpaRepository<CapsuleContent,Long>{ List<CapsuleContent> findByCapsuleIdOrderByCreatedAtAsc(Long capsuleId); long countByCapsuleIdAndHiddenFalse(Long capsuleId); }
