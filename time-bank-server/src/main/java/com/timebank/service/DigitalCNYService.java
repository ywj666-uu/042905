package com.timebank.service;

import com.timebank.entity.CrossCityTransfer;
import com.timebank.entity.DigitalCNYTransaction;
import com.timebank.repository.DigitalCNYTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class DigitalCNYService {
    
    private final DigitalCNYTransactionRepository transactionRepository;
    
    @Value("${digital-cny.simulate:true}")
    private Boolean simulateMode;
    
    @Value("${digital-cny.settlement-delay:1000}")
    private Long settlementDelay;
    
    private static final String SIMULATED_WALLET_PREFIX = "0000000000";
    
    private final Map<String, String> userWallets = new ConcurrentHashMap<>();
    private final Map<String, Double> walletBalances = new ConcurrentHashMap<>();
    
    @Transactional
    public DigitalCNYTransaction createTransaction(
            CrossCityTransfer transfer,
            String fromWalletAddress,
            String toWalletAddress,
            Double amount,
            String transactionType
    ) {
        String transactionId = generateTransactionId();
        
        DigitalCNYTransaction tx = new DigitalCNYTransaction();
        tx.setTransactionId(transactionId);
        tx.setCrossCityTransferId(transfer.getTransferId());
        tx.setFromUser(transfer.getFromUser());
        tx.setToUser(transfer.getToUser());
        tx.setFromWalletAddress(fromWalletAddress != null ? fromWalletAddress : getOrCreateWallet(transfer.getFromUser().getId()));
        tx.setToWalletAddress(toWalletAddress != null ? toWalletAddress : (transfer.getToUser() != null ? getOrCreateWallet(transfer.getToUser().getId()) : "0000000000000000"));
        tx.setAmount(amount);
        tx.setCurrency("CNY");
        tx.setExchangeRateToTimeCoin(transfer.getExchangeRate());
        tx.setTimeCoinAmount(amount * transfer.getExchangeRate());
        tx.setTransactionType(transactionType);
        tx.setStatus(DigitalCNYTransaction.Status.PENDING.name());
        tx.setFromCity(transfer.getFromCity());
        tx.setToCity(transfer.getToCity());
        tx.setSettlementChannel(DigitalCNYTransaction.SettlementChannel.SIMULATED.name());
        tx.setTestMode(simulateMode);
        tx.setInitiatedAt(LocalDateTime.now());
        
        return transactionRepository.save(tx);
    }
    
    @Transactional
    public String simulateSettlement(CrossCityTransfer transfer) {
        DigitalCNYTransaction tx = createTransaction(
                transfer,
                null,
                null,
                transfer.getAmount(),
                DigitalCNYTransaction.TransactionType.CROSS_CITY_TRANSFER.name()
        );
        
        tx.setStatus(DigitalCNYTransaction.Status.SUBMITTED.name());
        tx.setSubmittedAt(LocalDateTime.now());
        tx = transactionRepository.save(tx);
        
        try {
            Thread.sleep(settlementDelay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Settlement delay interrupted");
        }
        
        tx.setStatus(DigitalCNYTransaction.Status.CONFIRMING.name());
        tx = transactionRepository.save(tx);
        
        try {
            Thread.sleep(settlementDelay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Settlement delay interrupted");
        }
        
        tx.setStatus(DigitalCNYTransaction.Status.SETTLING.name());
        tx.setSettledAt(LocalDateTime.now());
        tx = transactionRepository.save(tx);
        
        try {
            Thread.sleep(settlementDelay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Settlement delay interrupted");
        }
        
        tx.setStatus(DigitalCNYTransaction.Status.COMPLETED.name());
        tx.setCompletedAt(LocalDateTime.now());
        tx.setBankTransactionId(generateBankTransactionId());
        tx = transactionRepository.save(tx);
        
        log.info("Digital CNY transaction completed: {} -> {}", tx.getTransactionId(), tx.getStatus());
        
        return tx.getTransactionId();
    }
    
    @Transactional
    public DigitalCNYTransaction processRealPayment(String transactionId) {
        if (simulateMode) {
            log.warn("Real payment not supported in simulate mode");
            return transactionRepository.findByTransactionId(transactionId).orElse(null);
        }
        
        DigitalCNYTransaction tx = transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        
        return tx;
    }
    
    @Transactional(readOnly = true)
    public Optional<DigitalCNYTransaction> getTransactionById(Long id) {
        return transactionRepository.findById(id);
    }
    
    @Transactional(readOnly = true)
    public Optional<DigitalCNYTransaction> getTransactionByTransactionId(String transactionId) {
        return transactionRepository.findByTransactionId(transactionId);
    }
    
    @Transactional(readOnly = true)
    public Optional<DigitalCNYTransaction> getTransactionByCrossCityTransferId(String transferId) {
        return transactionRepository.findByCrossCityTransferId(transferId);
    }
    
    @Transactional(readOnly = true)
    public List<DigitalCNYTransaction> getTransactionsByUser(Long userId) {
        return transactionRepository.findByUserInvolved(userId);
    }
    
    @Transactional(readOnly = true)
    public List<DigitalCNYTransaction> getTransactionsByCity(String city) {
        return transactionRepository.findByCity(city);
    }
    
    @Transactional(readOnly = true)
    public Map<String, Object> getSettlementStats(String city) {
        Map<String, Object> stats = new HashMap<>();
        
        Double outgoingAmount = transactionRepository.sumOutgoingAmountByCity(city);
        Double incomingAmount = transactionRepository.sumIncomingAmountByCity(city);
        long outgoingCount = transactionRepository.countOutgoingByCity(city);
        long incomingCount = transactionRepository.countIncomingByCity(city);
        
        stats.put("city", city);
        stats.put("outgoingAmount", outgoingAmount != null ? outgoingAmount : 0.0);
        stats.put("incomingAmount", incomingAmount != null ? incomingAmount : 0.0);
        stats.put("netFlow", (outgoingAmount != null ? outgoingAmount : 0.0) - (incomingAmount != null ? incomingAmount : 0.0));
        stats.put("outgoingCount", outgoingCount);
        stats.put("incomingCount", incomingCount);
        stats.put("simulateMode", simulateMode);
        
        return stats;
    }
    
    public String getOrCreateWallet(Long userId) {
        return userWallets.computeIfAbsent(String.valueOf(userId), k -> {
            String walletAddress = generateWalletAddress();
            walletBalances.put(walletAddress, 100000.0);
            log.info("Created simulated wallet for user {}: {}", userId, walletAddress);
            return walletAddress;
        });
    }
    
    public Double getWalletBalance(String walletAddress) {
        return walletBalances.getOrDefault(walletAddress, 0.0);
    }
    
    private String generateTransactionId() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = String.format("%06d", new Random().nextInt(1000000));
        return "DCNY-" + timestamp + "-" + random;
    }
    
    private String generateBankTransactionId() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = String.format("%08d", new Random().nextInt(100000000));
        return "BANK-" + timestamp + random;
    }
    
    private String generateWalletAddress() {
        StringBuilder sb = new StringBuilder(SIMULATED_WALLET_PREFIX);
        Random random = new Random();
        for (int i = 0; i < 12; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
    
    @Transactional
    public Map<String, Object> simulateTransfer(String fromWallet, String toWallet, Double amount) {
        Map<String, Object> result = new HashMap<>();
        
        if (!simulateMode) {
            result.put("success", false);
            result.put("error", "Real payment not supported");
            return result;
        }
        
        Double fromBalance = walletBalances.getOrDefault(fromWallet, 0.0);
        
        if (fromBalance < amount) {
            result.put("success", false);
            result.put("error", "Insufficient balance");
            result.put("balance", fromBalance);
            return result;
        }
        
        walletBalances.put(fromWallet, fromBalance - amount);
        walletBalances.put(toWallet, walletBalances.getOrDefault(toWallet, 0.0) + amount);
        
        result.put("success", true);
        result.put("transactionId", generateTransactionId());
        result.put("fromWallet", fromWallet);
        result.put("toWallet", toWallet);
        result.put("amount", amount);
        result.put("timestamp", LocalDateTime.now().toString());
        result.put("fromBalanceAfter", walletBalances.get(fromWallet));
        result.put("toBalanceAfter", walletBalances.get(toWallet));
        
        log.info("Simulated transfer: {} -> {}, amount: {}", fromWallet, toWallet, amount);
        
        return result;
    }
    
    @Transactional(readOnly = true)
    public Map<String, Object> getSystemStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("simulateMode", simulateMode);
        status.put("settlementDelayMs", settlementDelay);
        status.put("registeredWallets", userWallets.size());
        status.put("totalTransactions", transactionRepository.count());
        status.put("completedTransactions", transactionRepository.findByStatusOrderByCreatedAtDesc("COMPLETED").size());
        
        return status;
    }
}
