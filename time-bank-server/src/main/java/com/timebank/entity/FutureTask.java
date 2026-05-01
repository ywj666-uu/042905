package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "future_tasks")
public class FutureTask {
    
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
    
    @Column(name = "category", nullable = false)
    private String category;
    
    @Column(name = "base_reward", nullable = false, columnDefinition = "DECIMAL(5,2)")
    private Double baseReward;
    
    @Column(name = "extra_reward", columnDefinition = "DECIMAL(5,2) DEFAULT 0")
    private Double extraReward = 0.0;
    
    @Column(name = "urgency_level", nullable = false)
    private Integer urgencyLevel = 1;
    
    @Column(name = "target_date", nullable = false)
    private LocalDateTime targetDate;
    
    @Column(name = "location", nullable = false)
    private String location;
    
    @Column(name = "contact_info", nullable = false)
    private String contactInfo;
    
    @Column(name = "max_accept_count", nullable = false, columnDefinition = "INT DEFAULT 1")
    private Integer maxAcceptCount = 1;
    
    @Column(name = "current_accept_count", columnDefinition = "INT DEFAULT 0")
    private Integer currentAcceptCount = 0;
    
    @Column(name = "status", nullable = false)
    private String status = "open";
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "accepted_user_id")
    private User acceptedUser;
    
    @Column(name = "publish_date", nullable = false, updatable = false)
    private LocalDateTime publishDate;
    
    @Column(name = "expire_date", nullable = false)
    private LocalDateTime expireDate;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        publishDate = LocalDateTime.now();
        if (expireDate == null) {
            expireDate = targetDate.minusDays(1);
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public Double getTotalReward() {
        return (baseReward != null ? baseReward : 0) + (extraReward != null ? extraReward : 0);
    }
    
    public boolean canAccept() {
        return "open".equals(status) && currentAcceptCount < maxAcceptCount;
    }
    
    public boolean isExpired() {
        return expireDate.isBefore(LocalDateTime.now());
    }
    
    public Integer getDaysUntilTarget() {
        if (targetDate == null) return 0;
        return (int) java.time.Duration.between(LocalDateTime.now(), targetDate).toDays();
    }
}
