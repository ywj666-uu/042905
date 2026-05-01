package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "ar_treasures")
public class ARTreasure {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hunt_id", nullable = false)
    private ARTreasureHunt treasureHunt;
    
    @Column(name = "treasure_type", nullable = false)
    private String treasureType;
    
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "latitude", nullable = false)
    private Double latitude;
    
    @Column(name = "longitude", nullable = false)
    private Double longitude;
    
    @Column(name = "location_address")
    private String locationAddress;
    
    @Column(name = "discovery_radius_meters", nullable = false, columnDefinition = "INT DEFAULT 20")
    private Integer discoveryRadiusMeters = 20;
    
    @Column(name = "ar_model_url")
    private String arModelUrl;
    
    @Column(name = "ar_marker_image_url")
    private String arMarkerImageUrl;
    
    @Column(name = "treasure_icon")
    private String treasureIcon;
    
    @Column(name = "reward_amount", columnDefinition = "DECIMAL(10,2) DEFAULT 5")
    private Double rewardAmount = 5.0;
    
    @Column(name = "bonus_reward_amount", columnDefinition = "DECIMAL(10,2) DEFAULT 0")
    private Double bonusRewardAmount = 0.0;
    
    @Column(name = "rarity", nullable = false, columnDefinition = "VARCHAR(20) DEFAULT 'common'")
    private String rarity = "common";
    
    @Column(name = "is_hidden", nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean isHidden = true;
    
    @Column(name = "is_found", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isFound = false;
    
    @Column(name = "found_by_id")
    private Long foundById;
    
    @Column(name = "found_at")
    private LocalDateTime foundAt;
    
    @Column(name = "found_distance_meters")
    private Double foundDistanceMeters;
    
    @Column(name = "hunt_order", nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer huntOrder = 0;
    
    @Column(name = "clue_json", columnDefinition = "TEXT")
    private String clueJson;
    
    @Column(name = "hint_text", columnDefinition = "TEXT")
    private String hintText;
    
    @Column(name = "story_text", columnDefinition = "TEXT")
    private String storyText;
    
    @Column(name = "interaction_count", columnDefinition = "INT DEFAULT 0")
    private Integer interactionCount = 0;
    
    @Column(name = "view_count", columnDefinition = "INT DEFAULT 0")
    private Integer viewCount = 0;
    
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
    
    public enum TreasureType {
        DONATION_BOX("捐赠宝箱"),
        SERVICE_TOKEN("服务令牌"),
        GOLDEN_HEART("金色爱心"),
        MAGIC_KEY("魔法钥匙"),
        STAR_FRAGMENT("星星碎片"),
        RAINBOW_CRYSTAL("彩虹水晶");
        
        private final String description;
        
        TreasureType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum Rarity {
        COMMON("普通", 1.0, 5.0),
        UNCOMMON("罕见", 1.5, 7.5),
        RARE("稀有", 2.0, 10.0),
        EPIC("史诗", 3.0, 15.0),
        LEGENDARY("传说", 5.0, 25.0);
        
        private final String description;
        private final Double rewardMultiplier;
        private final Double baseReward;
        
        Rarity(String description, Double rewardMultiplier, Double baseReward) {
            this.description = description;
            this.rewardMultiplier = rewardMultiplier;
            this.baseReward = baseReward;
        }
        
        public String getDescription() {
            return description;
        }
        
        public Double getRewardMultiplier() {
            return rewardMultiplier;
        }
        
        public Double getBaseReward() {
            return baseReward;
        }
    }
}
