package com.timebank.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OrderDTO {
    
    private Long id;
    
    private Long serviceId;
    
    private String serviceTitle;
    
    private Long consumerId;
    
    private String consumerName;
    
    private Long providerId;
    
    private String providerName;
    
    private Double timeAmount;
    
    private LocalDateTime serviceDate;
    
    private String serviceLocation;
    
    private String contactPhone;
    
    private String remark;
    
    private String status;
    
    private Integer providerRating;
    
    private Integer consumerRating;
    
    private String providerComment;
    
    private String consumerComment;
    
    private LocalDateTime createdAt;
}
