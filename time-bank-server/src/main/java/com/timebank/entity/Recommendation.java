package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "recommendations")
public class Recommendation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "recommendation_type", nullable = false)
    private String recommendationType;
    
    @Column(name = "target_type", nullable = false)
    private String targetType;
    
    @Column(name = "target_id", nullable = false)
    private Long targetId;
    
    @Column(name = "target_title")
    private String targetTitle;
    
    @Column(name = "target_description", columnDefinition = "TEXT")
    private String targetDescription;
    
    @Column(name = "target_category")
    private String targetCategory;
    
    @Column(name = "target_price", columnDefinition = "DECIMAL(10,2)")
    private Double targetPrice;
    
    @Column(name = "target_location")
    private String targetLocation;
    
    @Column(name = "target_image_url")
    private String targetImageUrl;
    
    @Column(name = "score", nullable = false, columnDefinition = "DECIMAL(5,4) DEFAULT 0.5")
    private Double score = 0.5;
    
    @Column(name = "reasons_json", columnDefinition = "TEXT")
    private String reasonsJson;
    
    @Column(name = "ai_generated")
    private Boolean aiGenerated = true;
    
    @Column(name = "ai_model_used")
    private String aiModelUsed;
    
    @Column(name = "is_displayed")
    private Boolean isDisplayed = false;
    
    @Column(name = "is_clicked")
    private Boolean isClicked = false;
    
    @Column(name = "is_interacted")
    private Boolean isInteracted = false;
    
    @Column(name = "displayed_at")
    private LocalDateTime displayedAt;
    
    @Column(name = "clicked_at")
    private LocalDateTime clickedAt;
    
    @Column(name = "interacted_at")
    private LocalDateTime interactedAt;
    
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
    
    public enum RecommendationType {
        PERSONALIZED("个性化推荐"),
        TRENDING("热门推荐"),
        SIMILAR("相似推荐"),
        COLLABORATIVE("协同过滤"),
        AI_PREDICTED("AI预测"),
        DONATION("捐赠推荐"),
        SERVICE("服务推荐"),
        BENEFICIARY("受助对象推荐");
        
        private final String description;
        
        RecommendationType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum TargetType {
        SERVICE("服务"),
        BENEFICIARY("受助对象"),
        DONATION("捐赠"),
        SKILL_FUSION("技能融合任务"),
        FUTURE_TASK("未来任务");
        
        private final String description;
        
        TargetType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
