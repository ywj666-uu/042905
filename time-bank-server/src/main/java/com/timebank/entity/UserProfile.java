package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
@Entity
@Table(name = "user_profiles")
public class UserProfile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
    
    @Column(name = "skills_json", columnDefinition = "TEXT")
    private String skillsJson;
    
    @Column(name = "interests_json", columnDefinition = "TEXT")
    private String interestsJson;
    
    @Column(name = "behavior_tags_json", columnDefinition = "TEXT")
    private String behaviorTagsJson;
    
    @Column(name = "preferred_categories_json", columnDefinition = "TEXT")
    private String preferredCategoriesJson;
    
    @Column(name = "donation_pattern_json", columnDefinition = "TEXT")
    private String donationPatternJson;
    
    @Column(name = "service_pattern_json", columnDefinition = "TEXT")
    private String servicePatternJson;
    
    @Column(name = "active_hours_json", columnDefinition = "TEXT")
    private String activeHoursJson;
    
    @Column(name = "location_preference")
    private String locationPreference;
    
    @Column(name = "price_range_min", columnDefinition = "DECIMAL(10,2)")
    private Double priceRangeMin = 0.0;
    
    @Column(name = "price_range_max", columnDefinition = "DECIMAL(10,2)")
    private Double priceRangeMax = 100.0;
    
    @Column(name = "total_services_provided", columnDefinition = "INT DEFAULT 0")
    private Integer totalServicesProvided = 0;
    
    @Column(name = "total_services_consumed", columnDefinition = "INT DEFAULT 0")
    private Integer totalServicesConsumed = 0;
    
    @Column(name = "total_donations", columnDefinition = "INT DEFAULT 0")
    private Integer totalDonations = 0;
    
    @Column(name = "total_donation_amount", columnDefinition = "DECIMAL(10,2) DEFAULT 0")
    private Double totalDonationAmount = 0.0;
    
    @Column(name = "average_rating", columnDefinition = "DECIMAL(3,2) DEFAULT 5.0")
    private Double averageRating = 5.0;
    
    @Column(name = "credit_score", columnDefinition = "INT DEFAULT 100")
    private Integer creditScore = 100;
    
    @Column(name = "persona_type")
    private String personaType;
    
    @Column(name = "persona_confidence", columnDefinition = "DECIMAL(5,4)")
    private Double personaConfidence;
    
    @Column(name = "recommendation_vector_json", columnDefinition = "TEXT")
    private String recommendationVectorJson;
    
    @Column(name = "last_updated_at")
    private LocalDateTime lastUpdatedAt;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        lastUpdatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public enum PersonaType {
        GIVER("慷慨给予者"),
        RECEIVER("需求接收者"),
        BALANCED("平衡互助者"),
        VOLUNTEER("热心志愿者"),
        LEARNER("学习探索者"),
        PROFESSIONAL("专业服务者");
        
        private final String description;
        
        PersonaType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
