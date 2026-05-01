package com.timebank.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "simulated_blocks")
public class SimulatedBlock {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "chain_id", nullable = false)
    private String chainId;
    
    @Column(name = "block_number", unique = true, nullable = false)
    private Long blockNumber;
    
    @Column(name = "block_hash", unique = true, nullable = false)
    private String blockHash;
    
    @Column(name = "previous_block_hash")
    private String previousBlockHash;
    
    @Column(name = "merkle_root")
    private String merkleRoot;
    
    @Column(name = "nonce", columnDefinition = "BIGINT DEFAULT 0")
    private Long nonce = 0L;
    
    @Column(name = "difficulty", columnDefinition = "INT DEFAULT 1")
    private Integer difficulty = 1;
    
    @Column(name = "mined_by")
    private String minedBy;
    
    @Column(name = "transaction_count", columnDefinition = "INT DEFAULT 0")
    private Integer transactionCount = 0;
    
    @Column(name = "transactions_json", columnDefinition = "TEXT")
    private String transactionsJson;
    
    @Column(name = "from_city")
    private String fromCity;
    
    @Column(name = "to_city")
    private String toCity;
    
    @Column(name = "total_amount", columnDefinition = "DECIMAL(20,2) DEFAULT 0")
    private Double totalAmount = 0.0;
    
    @Column(name = "total_fees", columnDefinition = "DECIMAL(20,2) DEFAULT 0")
    private Double totalFees = 0.0;
    
    @Column(name = "status", nullable = false, columnDefinition = "VARCHAR(20) DEFAULT 'pending'")
    private String status = "pending";
    
    @Column(name = "consensus_type", nullable = false)
    private String consensusType;
    
    @Column(name = "validators_json", columnDefinition = "TEXT")
    private String validatorsJson;
    
    @Column(name = "signatures_json", columnDefinition = "TEXT")
    private String signaturesJson;
    
    @Column(name = "metadata_json", columnDefinition = "TEXT")
    private String metadataJson;
    
    @Column(name = "block_timestamp", nullable = false)
    private LocalDateTime blockTimestamp;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (blockTimestamp == null) {
            blockTimestamp = LocalDateTime.now();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public enum Status {
        PENDING("待确认"),
        MINING("挖矿中"),
        CONFIRMED("已确认"),
        FINALIZED("已最终确认"),
        ORPHANED("孤块");
        
        private final String description;
        
        Status(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum ConsensusType {
        PROOF_OF_STAKE("权益证明"),
        PROOF_OF_PARTICIPATION("参与证明"),
        PROOF_OF_AUTHORITY("权威证明"),
        PRACTICAL_BFT("实用拜占庭容错");
        
        private final String description;
        
        ConsensusType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
