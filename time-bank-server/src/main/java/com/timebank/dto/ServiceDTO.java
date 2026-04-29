package com.timebank.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

@Data
public class ServiceDTO {
    
    private Long id;
    
    @NotBlank(message = "服务标题不能为空")
    private String title;
    
    private String description;
    
    @NotBlank(message = "服务分类不能为空")
    private String category;
    
    @NotNull(message = "时间价格不能为空")
    @Positive(message = "时间价格必须大于0")
    private Double timePrice;
    
    private String location;
    
    private String contactInfo;
    
    private String status;
    
    private Long providerId;
    
    private String providerName;
}
