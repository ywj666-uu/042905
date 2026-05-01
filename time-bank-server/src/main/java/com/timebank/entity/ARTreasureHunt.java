package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "ar_treasure_hunts")
public class ARTreasureHunt {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "city", nullable = false)
    private String city;
    
    @Column(name = "center_latitude", nullable = false)
    private Double centerLatitude;
    
    @Column(name = "center_longitude", nullable = false)
    private Double centerLongitude;
    
    @Column(name = "search_radius_meters", nullable = false, columnDefinition = "INT DEFAULT 500")
    private Integer searchRadiusMeters = 500;
    
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    @Column(name = "status", nullable = false, columnDefinition = "VARCHAR(20) DEFAULT 'draft'")
    private String status = "draft";
    
    @Column(name = "max_participants", columnDefinition = "INT DEFAULT 100")
    private Integer maxParticipants = 100;
    
    @Column(name = "total_reward_amount", columnDefinition = "DECIMAL(10,2) DEFAULT 0")
    private Double totalRewardAmount = 0.0;
    
    @Column(name = "reward_per_treasure_base", columnDefinition = "DECIMAL(10,2) DEFAULT 5")
    private Double rewardPerTreasureBase = 5.0;
    
    @Column(name = "donation_id")
    private Long donationId;
    
    @Column(name = "beneficiary_id")
    private Long beneficiaryId;
    
    @Column(name = "beneficiary_name")
    private String beneficiaryName;
    
    @Column(name = "donation_type")
    private String donationType;
    
    @Column(name = "item_name")
    private String itemName;
    
    @Column(name = "item_description", columnDefinition = "TEXT")
    private String itemDescription;
    
    @Column(name = "item_image_url")
    private String itemImageUrl;
    
    @Column(name = "pickup_latitude")
    private Double pickupLatitude;
    
    @Column(name = "pickup_longitude")
    private Double pickupLongitude;
    
    @Column(name = "pickup_address")
    private String pickupAddress;
    
    @Column(name = "hunt_type", nullable = false, columnDefinition = "VARCHAR(20) DEFAULT 'donation'")
    private String huntType = "donation";
    
    @Column(name = "created_by_id")
    private Long createdById;
    
    @Column(name = "participant_count", columnDefinition = "INT DEFAULT 0")
    private Integer participantCount = 0;
    
    @Column(name = "treasures_found_count", columnDefinition = "INT DEFAULT 0")
    private Integer treasuresFoundCount = 0;
    
    @Column(name = "total_rewards_distributed", columnDefinition = "DECIMAL(10,2) DEFAULT 0")
    private Double totalRewardsDistributed = 0.0;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "treasureHunt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ARTreasure> treasures = new ArrayList<>();
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public enum Status {
        DRAFT("草稿"),
        ACTIVE("进行中"),
        PAUSED("暂停"),
        COMPLETED("已完成"),
        CANCELLED("已取消");
        
        private final String description;
        
        Status(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum HuntType {
        DONATION("物品捐赠"),
        SERVICE("服务提供"),
        CHARITY("公益活动"),
        EVENT("社区活动");
        
        private final String description;
        
        HuntType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
