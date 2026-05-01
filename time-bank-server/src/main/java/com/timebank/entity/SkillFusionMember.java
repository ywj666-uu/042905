package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "skill_fusion_members")
public class SkillFusionMember {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "task_id", nullable = false)
    private SkillFusionTask fusionTask;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "skill_contribution", nullable = false)
    private String skillContribution;
    
    @Column(name = "weight", nullable = false, columnDefinition = "DECIMAL(5,2) DEFAULT 1.0")
    private Double weight = 1.0;
    
    @Column(name = "status", nullable = false)
    private String status = "active";
    
    @Column(name = "reward_amount", columnDefinition = "DECIMAL(10,2)")
    private Double rewardAmount;
    
    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @PrePersist
    protected void onCreate() {
        joinedAt = LocalDateTime.now();
    }
}
