package com.timebank.repository;

import com.timebank.entity.SkillFusionMember;
import com.timebank.entity.SkillFusionTask;
import com.timebank.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SkillFusionMemberRepository extends JpaRepository<SkillFusionMember, Long> {
    
    List<SkillFusionMember> findByFusionTaskOrderByJoinedAtAsc(SkillFusionTask task);
    
    List<SkillFusionMember> findByUserOrderByJoinedAtDesc(User user);
    
    @Query("SELECT m FROM SkillFusionMember m WHERE m.fusionTask = :task AND m.status = 'active' ORDER BY m.joinedAt ASC")
    List<SkillFusionMember> findActiveMembersByTask(SkillFusionTask task);
    
    @Query("SELECT m FROM SkillFusionMember m WHERE m.fusionTask = :task AND m.user = :user")
    Optional<SkillFusionMember> findByTaskAndUser(SkillFusionTask task, User user);
    
    @Query("SELECT COUNT(m) FROM SkillFusionMember m WHERE m.fusionTask = :task AND m.status = 'active'")
    long countActiveMembersByTask(SkillFusionTask task);
    
    @Query("SELECT COUNT(m) FROM SkillFusionMember m WHERE m.user = :user AND m.status = 'active'")
    long countActiveTasksByUser(User user);
    
    @Query("SELECT m FROM SkillFusionMember m WHERE m.fusionTask.id = :taskId AND m.status = 'active'")
    List<SkillFusionMember> findActiveMembersByTaskId(Long taskId);
    
    @Query("SELECT m FROM SkillFusionMember m WHERE m.user.id = :userId ORDER BY m.joinedAt DESC")
    List<SkillFusionMember> findByUserId(Long userId);
    
    boolean existsByFusionTaskAndUser(SkillFusionTask task, User user);
}
