package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "transactions")
public class Transaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id")
    private Order order;
    
    @Column(name = "transaction_type", nullable = false)
    private String transactionType;
    
    @Column(name = "time_amount", nullable = false, columnDefinition = "DECIMAL(10,2)")
    private Double timeAmount;
    
    @Column(name = "balance_before", nullable = false, columnDefinition = "DECIMAL(10,2)")
    private Double balanceBefore;
    
    @Column(name = "balance_after", nullable = false, columnDefinition = "DECIMAL(10,2)")
    private Double balanceAfter;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "related_user_id")
    private Long relatedUserId;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
