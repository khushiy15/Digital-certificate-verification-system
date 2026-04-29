package com.project.certificate.repository;

import com.project.certificate.model.VerificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Map;

public interface VerificationLogRepository extends JpaRepository<VerificationLog, Long> {
    
    @Query("SELECT v.status as status, COUNT(v) as count FROM VerificationLog v GROUP BY v.status")
    List<Map<String, Object>> getVerificationStats();

    List<VerificationLog> findTop10ByOrderByTimestampDesc();
}