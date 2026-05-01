package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;

@Data
@Entity
@Table(name = "skill_requirements")
public class SkillRequirement {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "task_id", nullable = false)
    private SkillFusionTask fusionTask;
    
    @Column(name = "skill_name", nullable = false)
    private String skillName;
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "required_count", nullable = false, columnDefinition = "INT DEFAULT 1")
    private Integer requiredCount = 1;
    
    @Column(name = "current_count", columnDefinition = "INT DEFAULT 0")
    private Integer currentCount = 0;
    
    @Column(name = "weight", nullable = false, columnDefinition = "DECIMAL(5,2) DEFAULT 1.0")
    private Double weight = 1.0;
    
    @Column(name = "is_mandatory", nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean mandatory = true;
}
