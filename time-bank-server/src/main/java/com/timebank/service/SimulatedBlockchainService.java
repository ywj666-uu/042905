package com.timebank.service;

import com.timebank.entity.CrossCityTransfer;
import com.timebank.entity.SimulatedBlock;
import com.timebank.repository.SimulatedBlockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

@Slf4j
@Service
@RequiredArgsConstructor
public class SimulatedBlockchainService {
    
    private final SimulatedBlockRepository blockRepository;
    
    @Value("${blockchain.chain-id:time-bank-chain}")
    private String chainId;
    
    @Value("${blockchain.block-interval:5000}")
    private Long blockInterval;
    
    @Value("${blockchain.consensus:proof-of-participation}")
    private String consensusType;
    
    private final Queue<Object> pendingTransactions = new ConcurrentLinkedQueue<>();
    private final Object blockMiningLock = new Object();
    
    private static final String GENESIS_BLOCK_HASH = "00000000000000000000000000000000";
    
    @Transactional
    public SimulatedBlock createGenesisBlock() {
        if (blockRepository.count() > 0) {
            return blockRepository.findLatestBlock(chainId).orElse(null);
        }
        
        SimulatedBlock genesisBlock = new SimulatedBlock();
        genesisBlock.setChainId(chainId);
        genesisBlock.setBlockNumber(0L);
        genesisBlock.setPreviousBlockHash(GENESIS_BLOCK_HASH);
        genesisBlock.setMerkleRoot(calculateMerkleRoot(Collections.emptyList()));
        genesisBlock.setNonce(0L);
        genesisBlock.setDifficulty(1);
        genesisBlock.setStatus(SimulatedBlock.Status.CONFIRMED.name());
        genesisBlock.setConsensusType(consensusType);
        genesisBlock.setTransactionCount(0);
        genesisBlock.setBlockTimestamp(LocalDateTime.now());
        genesisBlock.setBlockHash(calculateBlockHash(genesisBlock));
        
        return blockRepository.save(genesisBlock);
    }
    
    @Transactional
    public String submitTransfer(CrossCityTransfer transfer) {
        Map<String, Object> txData = new HashMap<>();
        txData.put("transferId", transfer.getTransferId());
        txData.put("fromCity", transfer.getFromCity());
        txData.put("toCity", transfer.getToCity());
        txData.put("amount", transfer.getAmount());
        txData.put("exchangeRate", transfer.getExchangeRate());
        txData.put("fee", transfer.getFeeAmount());
        txData.put("type", transfer.getTransferType());
        txData.put("timestamp", LocalDateTime.now().toString());
        
        pendingTransactions.offer(txData);
        
        String txHash = calculateTransactionHash(txData);
        
        log.info("Transaction submitted to blockchain: {} -> {}", transfer.getTransferId(), txHash);
        
        return txHash;
    }
    
    @Scheduled(fixedRateString = "${blockchain.block-interval:5000}")
    @Transactional
    public void mineBlock() {
        if (pendingTransactions.isEmpty()) {
            return;
        }
        
        synchronized (blockMiningLock) {
            if (pendingTransactions.isEmpty()) {
                return;
            }
            
            List<Object> transactionsToMine = new ArrayList<>();
            while (!pendingTransactions.isEmpty() && transactionsToMine.size() < 100) {
                transactionsToMine.add(pendingTransactions.poll());
            }
            
            if (transactionsToMine.isEmpty()) {
                return;
            }
            
            SimulatedBlock previousBlock = getLatestBlock();
            if (previousBlock == null) {
                previousBlock = createGenesisBlock();
            }
            
            SimulatedBlock newBlock = new SimulatedBlock();
            newBlock.setChainId(chainId);
            newBlock.setBlockNumber(previousBlock.getBlockNumber() + 1);
            newBlock.setPreviousBlockHash(previousBlock.getBlockHash());
            newBlock.setMerkleRoot(calculateMerkleRoot(transactionsToMine));
            newBlock.setNonce(generateNonce());
            newBlock.setDifficulty(1);
            newBlock.setStatus(SimulatedBlock.Status.MINING.name());
            newBlock.setConsensusType(consensusType);
            newBlock.setTransactionCount(transactionsToMine.size());
            newBlock.setBlockTimestamp(LocalDateTime.now());
            
            extractCrossCityData(transactionsToMine, newBlock);
            calculateTotals(transactionsToMine, newBlock);
            
            newBlock.setBlockHash(calculateBlockHash(newBlock));
            
            newBlock.setStatus(SimulatedBlock.Status.CONFIRMED.name());
            
            blockRepository.save(newBlock);
            
            log.info("Block mined: #{} with {} transactions, hash: {}", 
                    newBlock.getBlockNumber(), 
                    newBlock.getTransactionCount(),
                    newBlock.getBlockHash());
        }
    }
    
    private void extractCrossCityData(List<Object> transactions, SimulatedBlock block) {
        for (Object tx : transactions) {
            if (tx instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> txData = (Map<String, Object>) tx;
                String fromCity = (String) txData.get("fromCity");
                String toCity = (String) txData.get("toCity");
                
                if (fromCity != null && !fromCity.isEmpty()) {
                    block.setFromCity(fromCity);
                }
                if (toCity != null && !toCity.isEmpty()) {
                    block.setToCity(toCity);
                }
            }
        }
    }
    
    private void calculateTotals(List<Object> transactions, SimulatedBlock block) {
        double totalAmount = 0.0;
        double totalFees = 0.0;
        
        for (Object tx : transactions) {
            if (tx instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> txData = (Map<String, Object>) tx;
                
                Object amountObj = txData.get("amount");
                if (amountObj instanceof Number) {
                    totalAmount += ((Number) amountObj).doubleValue();
                }
                
                Object feeObj = txData.get("fee");
                if (feeObj instanceof Number) {
                    totalFees += ((Number) feeObj).doubleValue();
                }
            }
        }
        
        block.setTotalAmount(totalAmount);
        block.setTotalFees(totalFees);
    }
    
    @Transactional(readOnly = true)
    public SimulatedBlock getLatestBlock() {
        return blockRepository.findLatestBlock(chainId).orElseGet(this::createGenesisBlock);
    }
    
    @Transactional(readOnly = true)
    public Long getBlockHeight() {
        Long maxBlockNumber = blockRepository.findMaxBlockNumber(chainId);
        return maxBlockNumber != null ? maxBlockNumber : 0L;
    }
    
    @Transactional(readOnly = true)
    public Optional<SimulatedBlock> getBlockByNumber(Long blockNumber) {
        return blockRepository.findByBlockNumber(blockNumber);
    }
    
    @Transactional(readOnly = true)
    public Optional<SimulatedBlock> getBlockByHash(String blockHash) {
        return blockRepository.findByBlockHash(blockHash);
    }
    
    @Transactional(readOnly = true)
    public List<SimulatedBlock> getBlocksByCity(String city) {
        return blockRepository.findConfirmedBlocksByCity(city);
    }
    
    @Transactional(readOnly = true)
    public List<SimulatedBlock> getLatestBlocks(int count) {
        List<SimulatedBlock> blocks = blockRepository.findByChainIdOrderByBlockNumberDesc(chainId);
        return blocks.stream()
                .limit(count)
                .toList();
    }
    
    @Transactional(readOnly = true)
    public Map<String, Object> getBlockchainStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long blockCount = blockRepository.countBlocksByChainId(chainId);
        Double totalAmount = blockRepository.sumTotalAmountByChainId(chainId);
        
        stats.put("chainId", chainId);
        stats.put("blockHeight", getBlockHeight());
        stats.put("blockCount", blockCount);
        stats.put("totalAmountTransacted", totalAmount != null ? totalAmount : 0.0);
        stats.put("consensusType", consensusType);
        stats.put("blockIntervalMs", blockInterval);
        stats.put("pendingTransactions", pendingTransactions.size());
        
        return stats;
    }
    
    private String calculateBlockHash(SimulatedBlock block) {
        String data = block.getChainId() +
                block.getBlockNumber() +
                block.getPreviousBlockHash() +
                block.getMerkleRoot() +
                block.getNonce() +
                block.getBlockTimestamp().toString();
        
        return sha256(data);
    }
    
    private String calculateTransactionHash(Map<String, Object> txData) {
        String data = txData.toString();
        return sha256(data);
    }
    
    private String calculateMerkleRoot(List<Object> transactions) {
        if (transactions.isEmpty()) {
            return sha256("empty");
        }
        
        List<String> hashes = new ArrayList<>();
        for (Object tx : transactions) {
            if (tx instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> txData = (Map<String, Object>) tx;
                hashes.add(calculateTransactionHash(txData));
            }
        }
        
        while (hashes.size() > 1) {
            List<String> newHashes = new ArrayList<>();
            for (int i = 0; i < hashes.size(); i += 2) {
                String left = hashes.get(i);
                String right = (i + 1 < hashes.size()) ? hashes.get(i + 1) : left;
                newHashes.add(sha256(left + right));
            }
            hashes = newHashes;
        }
        
        return hashes.get(0);
    }
    
    private long generateNonce() {
        return new Random().nextLong(1000000);
    }
    
    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            log.error("SHA-256 algorithm not found", e);
            return UUID.randomUUID().toString().replace("-", "");
        }
    }
    
    @Transactional
    public SimulatedBlock submitManualBlock(Map<String, Object> data) {
        SimulatedBlock previousBlock = getLatestBlock();
        
        SimulatedBlock newBlock = new SimulatedBlock();
        newBlock.setChainId(chainId);
        newBlock.setBlockNumber(previousBlock.getBlockNumber() + 1);
        newBlock.setPreviousBlockHash(previousBlock.getBlockHash());
        newBlock.setMerkleRoot(sha256(data.toString()));
        newBlock.setNonce(generateNonce());
        newBlock.setDifficulty(1);
        newBlock.setStatus(SimulatedBlock.Status.CONFIRMED.name());
        newBlock.setConsensusType(consensusType);
        newBlock.setTransactionCount(1);
        newBlock.setBlockTimestamp(LocalDateTime.now());
        newBlock.setFromCity((String) data.get("fromCity"));
        newBlock.setToCity((String) data.get("toCity"));
        
        Object amount = data.get("amount");
        if (amount instanceof Number) {
            newBlock.setTotalAmount(((Number) amount).doubleValue());
        }
        
        newBlock.setBlockHash(calculateBlockHash(newBlock));
        
        return blockRepository.save(newBlock);
    }
}
