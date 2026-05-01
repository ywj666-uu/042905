package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "ocr_records")
public class OcrRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id")
    private Order order;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "image_url", nullable = false)
    private String imageUrl;
    
    @Column(name = "thumbnail_url")
    private String thumbnailUrl;
    
    @Column(name = "extracted_text", columnDefinition = "TEXT")
    private String extractedText;
    
    @Column(name = "recognized_content", columnDefinition = "JSON")
    private String recognizedContent;
    
    @Column(name = "status", nullable = false)
    private String status = "pending";
    
    @Column(name = "verification_result")
    private String verificationResult;
    
    @Column(name = "verification_status")
    private String verificationStatus = "pending";
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "verified_by")
    private User verifiedBy;
    
    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;
    
    @Column(name = "ocr_engine")
    private String ocrEngine;
    
    @Column(name = "confidence", columnDefinition = "DECIMAL(5,2)")
    private Double confidence;
    
    @Column(name = "error_message")
    private String errorMessage;
    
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
    
    public boolean isSuccess() {
        return "success".equals(status);
    }
    
    public boolean isPending() {
        return "pending".equals(status);
    }
    
    public boolean isFailed() {
        return "failed".equals(status);
    }
    
    public boolean isVerified() {
        return "verified".equals(verificationStatus);
    }
    
    public boolean isRejected() {
        return "rejected".equals(verificationStatus);
    }
}
