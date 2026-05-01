package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "donations")
public class Donation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "donor_id", nullable = false)
    private User donor;
    
    @Column(name = "donation_type", nullable = false)
    private String donationType;
    
    @Column(name = "item_name")
    private String itemName;
    
    @Column(name = "item_description", columnDefinition = "TEXT")
    private String itemDescription;
    
    @Column(name = "item_image_url")
    private String itemImageUrl;
    
    @Column(name = "item_condition")
    private String itemCondition;
    
    @Column(name = "time_amount", columnDefinition = "DECIMAL(10,2)")
    private Double timeAmount;
    
    @Column(name = "beneficiary_type", nullable = false)
    private String beneficiaryType;
    
    @Column(name = "beneficiary_name")
    private String beneficiaryName;
    
    @Column(name = "beneficiary_id")
    private Long beneficiaryId;
    
    @Column(name = "from_city")
    private String fromCity;
    
    @Column(name = "to_city")
    private String toCity;
    
    @Column(name = "cross_city_transfer_id")
    private String crossCityTransferId;
    
    @Column(name = "status", nullable = false)
    private String status = "pending";
    
    @Column(name = "approval_status")
    private String approvalStatus = "pending";
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "approved_by")
    private User approvedBy;
    
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;
    
    @Column(name = "pickup_location")
    private String pickupLocation;
    
    @Column(name = "pickup_latitude")
    private Double pickupLatitude;
    
    @Column(name = "pickup_longitude")
    private Double pickupLongitude;
    
    @Column(name = "pickup_time")
    private LocalDateTime pickupTime;
    
    @Column(name = "delivery_status")
    private String deliveryStatus;
    
    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;
    
    @Column(name = "donor_message", columnDefinition = "TEXT")
    private String donorMessage;
    
    @Column(name = "beneficiary_feedback", columnDefinition = "TEXT")
    private String beneficiaryFeedback;
    
    @Column(name = "is_anonymous", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean anonymous = false;
    
    @Column(name = "ar_treasure_hunt_id")
    private Long arTreasureHuntId;
    
    @Column(name = "ar_reward_amount")
    private Double arRewardAmount;
    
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
    
    public boolean isTimeDonation() {
        return "time".equals(donationType);
    }
    
    public boolean isItemDonation() {
        return "item".equals(donationType);
    }
    
    public boolean isApproved() {
        return "approved".equals(approvalStatus);
    }
    
    public boolean isRejected() {
        return "rejected".equals(approvalStatus);
    }
    
    public boolean isCompleted() {
        return "completed".equals(status);
    }
    
    public boolean isCrossCity() {
        return fromCity != null && toCity != null && !fromCity.equals(toCity);
    }
    
    public String getDisplayName() {
        if (Boolean.TRUE.equals(anonymous)) {
            return "爱心人士";
        }
        return donor.getNickname() != null ? donor.getNickname() : donor.getUsername();
    }
}
