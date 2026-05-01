package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "digital_cny_transactions")
public class DigitalCNYTransaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "transaction_id", unique = true, nullable = false)
    private String transactionId;
    
    @Column(name = "cross_city_transfer_id")
    private String crossCityTransferId;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "from_user_id")
    private User fromUser;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "to_user_id")
    private User toUser;
    
    @Column(name = "from_wallet_address")
    private String fromWalletAddress;
    
    @Column(name = "to_wallet_address")
    private String toWalletAddress;
    
    @Column(name = "amount", nullable = false, columnDefinition = "DECIMAL(20,2)")
    private Double amount;
    
    @Column(name = "currency", nullable = false, columnDefinition = "VARCHAR(10) DEFAULT 'CNY'")
    private String currency = "CNY";
    
    @Column(name = "exchange_rate_to_time_coin", columnDefinition = "DECIMAL(10,4) DEFAULT 1.0")
    private Double exchangeRateToTimeCoin = 1.0;
    
    @Column(name = "time_coin_amount", columnDefinition = "DECIMAL(20,2)")
    private Double timeCoinAmount;
    
    @Column(name = "transaction_type", nullable = false)
    private String transactionType;
    
    @Column(name = "smart_contract_address")
    private String smartContractAddress;
    
    @Column(name = "smart_contract_method")
    private String smartContractMethod;
    
    @Column(name = "smart_contract_params_json", columnDefinition = "TEXT")
    private String smartContractParamsJson;
    
    @Column(name = "blockchain_transaction_hash")
    private String blockchainTransactionHash;
    
    @Column(name = "block_number")
    private Long blockNumber;
    
    @Column(name = "status", nullable = false, columnDefinition = "VARCHAR(20) DEFAULT 'pending'")
    private String status = "pending";
    
    @Column(name = "payer_signature")
    private String payerSignature;
    
    @Column(name = "payee_signature")
    private String payeeSignature;
    
    @Column(name = "bank_transaction_id")
    private String bankTransactionId;
    
    @Column(name = "bank_response_json", columnDefinition = "TEXT")
    private String bankResponseJson;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "metadata_json", columnDefinition = "TEXT")
    private String metadataJson;
    
    @Column(name = "from_city")
    private String fromCity;
    
    @Column(name = "to_city")
    private String toCity;
    
    @Column(name = "settlement_channel")
    private String settlementChannel;
    
    @Column(name = "settlement_date")
    private LocalDateTime settlementDate;
    
    @Column(name = "initiated_at")
    private LocalDateTime initiatedAt;
    
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;
    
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
    
    @Column(name = "is_test_mode", nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean testMode = true;
    
    @Column(name = "simulation_data_json", columnDefinition = "TEXT")
    private String simulationDataJson;
    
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
    
    public enum TransactionType {
        CROSS_CITY_TRANSFER("跨城转账"),
        DONATION_SETTLEMENT("捐赠结算"),
        SERVICE_SETTLEMENT("服务结算"),
        TIME_COIN_EXCHANGE("时间币兑换"),
        WALLET_WITHDRAWAL("钱包提现"),
        WALLET_DEPOSIT("钱包充值");
        
        private final String description;
        
        TransactionType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum Status {
        PENDING("待处理"),
        INITIATED("已发起"),
        SIGNING("签名中"),
        SUBMITTED("已提交"),
        CONFIRMING("确认中"),
        CONFIRMED("已确认"),
        SETTLING("结算中"),
        SETTLED("已结算"),
        COMPLETED("已完成"),
        FAILED("失败"),
        REVERSED("已冲正");
        
        private final String description;
        
        Status(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum SettlementChannel {
        DIGITAL_CNY_DIRECT("数字人民币直连"),
        BANK_GATEWAY("银行网关"),
        THIRD_PARTY_PAYMENT("第三方支付"),
        SIMULATED("模拟结算");
        
        private final String description;
        
        SettlementChannel(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
