package com.timebank.repository;

import com.timebank.entity.RateLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RateLogRepository extends JpaRepository<RateLog, Long> {
    
    List<RateLog> findByCategoryOrderByCreatedAtDesc(String category);
    
    List<RateLog> findByRateTypeOrderByCreatedAtDesc(String rateType);
    
    @Query("SELECT r FROM RateLog r WHERE r.createdAt >= :startTime ORDER BY r.createdAt DESC")
    List<RateLog> findRecentLogs(LocalDateTime startTime);
    
    @Query("SELECT r FROM RateLog r WHERE r.category = :category AND r.createdAt >= :startTime ORDER BY r.createdAt DESC")
    List<RateLog> findRecentLogsByCategory(String category, LocalDateTime startTime);
    
    @Query("SELECT r FROM RateLog r ORDER BY r.createdAt DESC LIMIT :limit")
    List<RateLog> findLatestLogs(int limit);
    
    @Query("SELECT r FROM RateLog r WHERE r.triggerType = :triggerType ORDER BY r.createdAt DESC")
    List<RateLog> findByTriggerType(String triggerType);
    
    @Query("SELECT COUNT(r) FROM RateLog r WHERE r.category = :category AND r.createdAt >= :startTime")
    long countByCategorySince(String category, LocalDateTime startTime);
    
    @Query("SELECT AVG(r.newRate - r.oldRate) FROM RateLog r WHERE r.category = :category AND r.createdAt >= :startTime")
    Double getAverageChange(String category, LocalDateTime startTime);
}
