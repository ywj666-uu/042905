package com.timebank.repository;

import com.timebank.entity.FutureTask;
import com.timebank.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FutureTaskRepository extends JpaRepository<FutureTask, Long> {
    
    List<FutureTask> findByStatusOrderByPublishDateDesc(String status);
    
    List<FutureTask> findByStatusInOrderByPublishDateDesc(List<String> statuses);
    
    List<FutureTask> findByPublisherOrderByPublishDateDesc(User publisher);
    
    List<FutureTask> findByAcceptedUserOrderByPublishDateDesc(User acceptedUser);
    
    List<FutureTask> findByCategoryAndStatusOrderByPublishDateDesc(String category, String status);
    
    @Query("SELECT f FROM FutureTask f WHERE f.status = 'open' AND f.expireDate > :now ORDER BY f.urgencyLevel DESC, f.publishDate ASC")
    List<FutureTask> findOpenTasksOrderByUrgency(LocalDateTime now);
    
    @Query("SELECT f FROM FutureTask f WHERE f.status = 'open' AND f.targetDate > :now AND f.targetDate <= :future ORDER BY f.targetDate ASC")
    List<FutureTask> findUpcomingTasks(LocalDateTime now, LocalDateTime future);
    
    @Query("SELECT f FROM FutureTask f WHERE f.status = 'open' AND f.expireDate <= :now")
    List<FutureTask> findExpiredTasks(LocalDateTime now);
    
    @Query("SELECT f FROM FutureTask f WHERE f.location LIKE %:location% AND f.status = 'open'")
    List<FutureTask> findByLocationContaining(String location);
    
    @Query("SELECT COUNT(f) FROM FutureTask f WHERE f.publisher = :publisher AND f.status = 'open'")
    long countOpenTasksByPublisher(User publisher);
    
    @Query("SELECT COUNT(f) FROM FutureTask f WHERE f.publisher = :publisher AND f.status = 'completed'")
    long countCompletedTasksByPublisher(User publisher);
    
    @Query("SELECT f FROM FutureTask f WHERE f.status = 'open' ORDER BY f.publishDate DESC")
    List<FutureTask> findRecentOpenTasks();
    
    @Query("SELECT f FROM FutureTask f WHERE f.status = 'open' AND (f.title LIKE %:keyword% OR f.description LIKE %:keyword%)")
    List<FutureTask> searchTasks(String keyword);
}
