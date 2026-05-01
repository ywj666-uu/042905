package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "rate_logs")
public class RateLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rate_id")
    private DynamicRate dynamicRate;
    
    @Column(name = "category", nullable = false)
    private String category;
    
    @Column(name = "rate_type", nullable = false)
    private String rateType;
    
    @Column(name = "old_rate", nullable = false, columnDefinition = "DECIMAL(5,2)")
    private Double oldRate;
    
    @Column(name = "new_rate", nullable = false, columnDefinition = "DECIMAL(5,2)")
    private Double newRate;
    
    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;
    
    @Column(name = "trigger_type", nullable = false)
    private String triggerType;
    
    @Column(name = "supply_count", columnDefinition = "INT DEFAULT 0")
    private Integer supplyCount = 0;
    
    @Column(name = "demand_count", columnDefinition = "INT DEFAULT 0")
    private Integer demandCount = 0;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
