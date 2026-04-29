package com.timebank.repository;

import com.timebank.entity.SkillFusionTask;
import com.timebank.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkillFusionTaskRepository extends JpaRepository<SkillFusionTask, Long> {
    
    List<SkillFusionTask> findByStatusOrderByCreatedAtDesc(String status);
    
    List<SkillFusionTask> findByPublisherOrderByCreatedAtDesc(User publisher);
    
    @Query("SELECT s FROM SkillFusionTask s WHERE s.status = 'recruiting' ORDER BY s.createdAt DESC")
    List<SkillFusionTask> findRecruitingTasks();
    
    @Query("SELECT s FROM SkillFusionTask s WHERE s.status = 'recruiting' AND s.currentMembers < s.maxMembers ORDER BY s.createdAt DESC")
    List<SkillFusionTask> findAvailableTasks();
    
    @Query("SELECT s FROM SkillFusionTask s WHERE s.status IN ('recruiting', 'in_progress') ORDER BY s.createdAt DESC")
    List<SkillFusionTask> findActiveTasks();
    
    @Query("SELECT s FROM SkillFusionTask s WHERE s.status = 'recruiting' AND (s.title LIKE %:keyword% OR s.description LIKE %:keyword%)")
    List<SkillFusionTask> searchTasks(String keyword);
    
    @Query("SELECT COUNT(s) FROM SkillFusionTask s WHERE s.publisher = :publisher AND s.status = 'recruiting'")
    long countRecruitingTasksByPublisher(User publisher);
    
    @Query("SELECT COUNT(s) FROM SkillFusionTask s WHERE s.publisher = :publisher AND s.status = 'completed'")
    long countCompletedTasksByPublisher(User publisher);
    
    @Query("SELECT s FROM SkillFusionTask s WHERE s.status = 'recruiting' ORDER BY s.currentMembers ASC, s.createdAt DESC")
    List<SkillFusionTask> findTasksByMemberCount();
}
