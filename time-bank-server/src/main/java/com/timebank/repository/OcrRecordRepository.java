package com.timebank.repository;

import com.timebank.entity.OcrRecord;
import com.timebank.entity.Order;
import com.timebank.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OcrRecordRepository extends JpaRepository<OcrRecord, Long> {
    
    List<OcrRecord> findByOrderOrderByCreatedAtDesc(Order order);
    
    List<OcrRecord> findByUserOrderByCreatedAtDesc(User user);
    
    List<OcrRecord> findByStatusOrderByCreatedAtDesc(String status);
    
    List<OcrRecord> findByVerificationStatusOrderByCreatedAtDesc(String verificationStatus);
    
    @Query("SELECT o FROM OcrRecord o WHERE o.status = 'pending' ORDER BY o.createdAt ASC")
    List<OcrRecord> findPendingRecords();
    
    @Query("SELECT o FROM OcrRecord o WHERE o.status = 'success' AND o.verificationStatus = 'pending' ORDER BY o.createdAt ASC")
    List<OcrRecord> findPendingVerification();
    
    @Query("SELECT o FROM OcrRecord o WHERE o.user = :user AND o.createdAt >= :startTime ORDER BY o.createdAt DESC")
    List<OcrRecord> findByUserSince(User user, LocalDateTime startTime);
    
    @Query("SELECT o FROM OcrRecord o WHERE o.order = :order AND o.status = 'success' ORDER BY o.createdAt DESC")
    List<OcrRecord> findSuccessfulRecordsByOrder(Order order);
    
    @Query("SELECT COUNT(o) FROM OcrRecord o WHERE o.user = :user AND o.status = 'success'")
    long countSuccessfulByUser(User user);
    
    @Query("SELECT COUNT(o) FROM OcrRecord o WHERE o.user = :user AND o.verificationStatus = 'verified'")
    long countVerifiedByUser(User user);
    
    @Query("SELECT AVG(o.confidence) FROM OcrRecord o WHERE o.status = 'success' AND o.ocrEngine = :engine")
    Double getAverageConfidenceByEngine(String engine);
    
    @Query("SELECT o FROM OcrRecord o ORDER BY o.createdAt DESC LIMIT :limit")
    List<OcrRecord> findRecentRecords(int limit);
}
