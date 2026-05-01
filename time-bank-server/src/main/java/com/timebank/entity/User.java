package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String password;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    private String phone;
    
    private String nickname;
    
    @Column(name = "avatar_url")
    private String avatarUrl;
    
    @Column(name = "time_balance", columnDefinition = "DECIMAL(10,2) DEFAULT 0.00")
    private Double timeBalance = 0.00;
    
    @Column(name = "credit_score", columnDefinition = "INT DEFAULT 100")
    private Integer creditScore = 100;
    
    @Column(name = "total_services", columnDefinition = "INT DEFAULT 0")
    private Integer totalServices = 0;
    
    @Column(name = "total_orders", columnDefinition = "INT DEFAULT 0")
    private Integer totalOrders = 0;
    
    @Column(name = "city")
    private String city;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "is_active", columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean active = true;
    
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
