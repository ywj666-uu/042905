package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.DayOfWeek;

@Data
@Entity
@Table(name = "dynamic_rates")
public class DynamicRate {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "category", nullable = false)
    private String category;
    
    @Column(name = "rate_type", nullable = false)
    private String rateType;
    
    @Column(name = "base_rate", nullable = false, columnDefinition = "DECIMAL(5,2) DEFAULT 1.0")
    private Double baseRate = 1.0;
    
    @Column(name = "current_rate", nullable = false, columnDefinition = "DECIMAL(5,2) DEFAULT 1.0")
    private Double currentRate = 1.0;
    
    @Column(name = "min_rate", nullable = false, columnDefinition = "DECIMAL(5,2) DEFAULT 0.5")
    private Double minRate = 0.5;
    
    @Column(name = "max_rate", nullable = false, columnDefinition = "DECIMAL(5,2) DEFAULT 3.0")
    private Double maxRate = 3.0;
    
    @Column(name = "day_of_week")
    @Enumerated(EnumType.STRING)
    private DayOfWeek dayOfWeek;
    
    @Column(name = "start_hour")
    private Integer startHour;
    
    @Column(name = "end_hour")
    private Integer endHour;
    
    @Column(name = "is_active", nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean active = true;
    
    @Column(name = "condition_type")
    private String conditionType;
    
    @Column(name = "condition_value")
    private String conditionValue;
    
    @Column(name = "priority", nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer priority = 0;
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public boolean isTimeMatch(LocalDateTime time) {
        if (dayOfWeek != null && time.getDayOfWeek() != dayOfWeek) {
            return false;
        }
        if (startHour != null && endHour != null) {
            int hour = time.getHour();
            return hour >= startHour && hour < endHour;
        }
        return true;
    }
}
