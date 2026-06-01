package com.functions.project.repository;

import com.functions.project.models.ServiceLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;
import java.util.*;

@Repository
public interface ServiceLogRepository extends JpaRepository<ServiceLog, Long> {
    List<ServiceLog> findByUserEmail(String userEmail);

    @Query("SELECT l.action as action, l.userName as userName, COUNT(l) as count, " +
            "SUM(CASE WHEN l.status = 'Success' THEN 1 ELSE 0 END) as successCount, " +
            "SUM(CASE WHEN l.status = 'Failure' THEN 1 ELSE 0 END) as failureCount " +
            "FROM ServiceLog l GROUP BY l.action, l.userName")
    List<Map<String, Object>> getExecutionCounts();

    @Query("SELECT l.action as action, l.userName as userName, COUNT(l) as count, " +
            "SUM(CASE WHEN l.status = 'Success' THEN 1 ELSE 0 END) as successCount, " +
            "SUM(CASE WHEN l.status = 'Failure' THEN 1 ELSE 0 END) as failureCount " +
            "FROM ServiceLog l WHERE l.action LIKE %:task% GROUP BY l.action, l.userName")
    List<Map<String, Object>> getExecutionCountsByTask(String task);

    List<ServiceLog> findByActionContaining(String action);

    @Query("SELECT COUNT(l) FROM ServiceLog l WHERE l.action LIKE %:action%")
    long countByActionContaining(String action);

    @Query("SELECT COUNT(l) FROM ServiceLog l WHERE l.action LIKE %:action% AND l.timestamp >= :startDate")
    long countByActionContainingAndTimestampAfter(String action, java.time.LocalDateTime startDate);
}
