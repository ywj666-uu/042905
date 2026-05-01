package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "beneficiaries")
public class Beneficiary {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "type", nullable = false)
    private String type;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @Column(name = "contact_person")
    private String contactPerson;
    
    @Column(name = "contact_phone")
    private String contactPhone;
    
    @Column(name = "address")
    private String address;
    
    @Column(name = "city")
    private String city;
    
    @Column(name = "needs_description", columnDefinition = "TEXT")
    private String needsDescription;
    
    @Column(name = "total_received", columnDefinition = "DECIMAL(10,2) DEFAULT 0")
    private Double totalReceived = 0.0;
    
    @Column(name = "target_amount", columnDefinition = "DECIMAL(10,2)")
    private Double targetAmount;
    
    @Column(name = "donation_count", columnDefinition = "INT DEFAULT 0")
    private Integer donationCount = 0;
    
    @Column(name = "is_active", nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean active = true;
    
    @Column(name = "is_featured", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean featured = false;
    
    @Column(name = "priority", nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer priority = 0;
    
    @Column(name = "latitude")
    private Double latitude;
    
    @Column(name = "longitude")
    private Double longitude;
    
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
    
    public void addDonation(Double amount) {
        if (totalReceived == null) {
            totalReceived = 0.0;
        }
        totalReceived += amount;
        if (donationCount == null) {
            donationCount = 0;
        }
        donationCount++;
    }
}
