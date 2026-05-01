package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "cross_city_transfers")
public class CrossCityTransfer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "transfer_id", unique = true, nullable = false)
    private String transferId;
    
    @Column(name = "from_city", nullable = false)
    private String fromCity;
    
    @Column(name = "to_city", nullable = false)
    private String toCity;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "from_user_id", nullable = false)
    private User fromUser;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "to_user_id")
    private User toUser;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "beneficiary_id")
    private Beneficiary beneficiary;
    
    @Column(name = "transfer_type", nullable = false)
    private String transferType;
    
    @Column(name = "amount", nullable = false, columnDefinition = "DECIMAL(10,2)")
    private Double amount;
    
    @Column(name = "from_balance_before", columnDefinition = "DECIMAL(10,2)")
    private Double fromBalanceBefore;
    
    @Column(name = "from_balance_after", columnDefinition = "DECIMAL(10,2)")
    private Double fromBalanceAfter;
    
    @Column(name = "to_balance_before", columnDefinition = "DECIMAL(10,2)")
    private Double toBalanceBefore;
    
    @Column(name = "to_balance_after", columnDefinition = "DECIMAL(10,2)")
    private Double toBalanceAfter;
    
    @Column(name = "exchange_rate", columnDefinition = "DECIMAL(10,4) DEFAULT 1.0")
    private Double exchangeRate = 1.0;
    
    @Column(name = "fee_amount", columnDefinition = "DECIMAL(10,2) DEFAULT 0")
    private Double feeAmount = 0.0;
    
    @Column(name = "status", nullable = false, columnDefinition = "VARCHAR(20) DEFAULT 'pending'")
    private String status = "pending";
    
    @Column(name = "blockchain_transaction_hash")
    private String blockchainTransactionHash;
    
    @Column(name = "block_number")
    private Long blockNumber;
    
    @Column(name = "smart_contract_address")
    private String smartContractAddress;
    
    @Column(name = "smart_contract_method")
    private String smartContractMethod;
    
    @Column(name = "digital_cny_transaction_id")
    private String digitalCnyTransactionId;
    
    @Column(name = "digital_cny_status")
    private String digitalCnyStatus;
    
    @Column(name = "donation_id")
    private Long donationId;
    
    @Column(name = "order_id")
    private Long orderId;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "metadata_json", columnDefinition = "TEXT")
    private String metadataJson;
    
    @Column(name = "initiated_at")
    private LocalDateTime initiatedAt;
    
    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;
    
    @Column(name = "settled_at")
    private LocalDateTime settledAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @Column(name = "failed_at")
    private LocalDateTime failedAt;
    
    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (initiatedAt == null) {
            initiatedAt = LocalDateTime.now();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public enum TransferType {
        TIME_COIN_TRANSFER("时间币转账"),
        TIME_COIN_EXCHANGE("时间币兑换"),
        DONATION_TRANSFER("捐赠转账"),
        SERVICE_PAYMENT("服务支付"),
        CROSS_CITY_SETTLEMENT("跨城结算");
        
        private final String description;
        
        TransferType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum Status {
        PENDING("待处理"),
        INITIATED("已发起"),
        CONFIRMING("确认中"),
        CONFIRMED("已确认"),
        SETTLING("结算中"),
        SETTLED("已结算"),
        COMPLETED("已完成"),
        FAILED("失败"),
        CANCELLED("已取消");
        
        private final String description;
        
        Status(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public boolean isCrossCity() {
        return fromCity != null && toCity != null && !fromCity.equals(toCity);
    }
}
