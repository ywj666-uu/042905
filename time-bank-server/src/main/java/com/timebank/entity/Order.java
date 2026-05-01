package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "orders")
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "service_id", nullable = false)
    private Service service;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "consumer_id", nullable = false)
    private User consumer;
    
    @Column(name = "time_amount", nullable = false, columnDefinition = "DECIMAL(5,2)")
    private Double timeAmount;
    
    @Column(name = "service_date")
    private LocalDateTime serviceDate;
    
    @Column(name = "service_location")
    private String serviceLocation;
    
    @Column(name = "contact_phone")
    private String contactPhone;
    
    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;
    
    @Column(name = "status", nullable = false, columnDefinition = "VARCHAR(20) DEFAULT 'pending'")
    private String status = "pending";
    
    @Column(name = "provider_rating")
    private Integer providerRating;
    
    @Column(name = "consumer_rating")
    private Integer consumerRating;
    
    @Column(name = "provider_comment", columnDefinition = "TEXT")
    private String providerComment;
    
    @Column(name = "consumer_comment", columnDefinition = "TEXT")
    private String consumerComment;
    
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
}
