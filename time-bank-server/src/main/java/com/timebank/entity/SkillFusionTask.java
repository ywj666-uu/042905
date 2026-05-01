package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "skill_fusion_tasks")
public class SkillFusionTask {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "publisher_id", nullable = false)
    private User publisher;
    
    @Column(name = "title", nullable = false)
    private String title;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "total_reward", nullable = false, columnDefinition = "DECIMAL(10,2)")
    private Double totalReward;
    
    @Column(name = "location", nullable = false)
    private String location;
    
    @Column(name = "target_date")
    private LocalDateTime targetDate;
    
    @Column(name = "status", nullable = false)
    private String status = "recruiting";
    
    @Column(name = "min_members", nullable = false, columnDefinition = "INT DEFAULT 2")
    private Integer minMembers = 2;
    
    @Column(name = "max_members", nullable = false, columnDefinition = "INT DEFAULT 10")
    private Integer maxMembers = 10;
    
    @Column(name = "current_members", columnDefinition = "INT DEFAULT 0")
    private Integer currentMembers = 0;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "fusionTask", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SkillFusionMember> members = new ArrayList<>();
    
    @OneToMany(mappedBy = "fusionTask", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SkillRequirement> skillRequirements = new ArrayList<>();
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public boolean canJoin() {
        return "recruiting".equals(status) && currentMembers < maxMembers;
    }
    
    public boolean isFull() {
        return currentMembers >= maxMembers;
    }
    
    public boolean canStart() {
        return currentMembers >= minMembers && "recruiting".equals(status);
    }
    
    public void addMember(SkillFusionMember member) {
        members.add(member);
        member.setFusionTask(this);
        currentMembers++;
    }
    
    public void removeMember(SkillFusionMember member) {
        members.remove(member);
        member.setFusionTask(null);
        currentMembers--;
    }
}
