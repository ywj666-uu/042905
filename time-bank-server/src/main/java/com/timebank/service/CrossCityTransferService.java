package com.timebank.service;

import com.timebank.entity.*;
import com.timebank.repository.*;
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
public class CrossCityTransferService {
    
    private final CrossCityTransferRepository transferRepository;
    private final SimulatedBlockchainService blockchainService;
    private final DigitalCNYService digitalCNYService;
    private final UserRepository userRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final TransactionService transactionService;
    
    @Value("${blockchain.simulate:true}")
    private Boolean simulateBlockchain;
    
    @Value("${digital-cny.simulate:true}")
    private Boolean simulateDigitalCNY;
    
    private final Map<String, Double> cityExchangeRates = new ConcurrentHashMap<>();
    
    {
        cityExchangeRates.put("北京-上海", 1.05);
        cityExchangeRates.put("上海-北京", 0.95);
        cityExchangeRates.put("北京-广州", 1.08);
        cityExchangeRates.put("广州-北京", 0.92);
        cityExchangeRates.put("上海-广州", 1.02);
        cityExchangeRates.put("广州-上海", 0.98);
        cityExchangeRates.put("深圳-北京", 1.05);
        cityExchangeRates.put("北京-深圳", 0.95);
        cityExchangeRates.put("深圳-上海", 1.03);
        cityExchangeRates.put("上海-深圳", 0.97);
    }
    
    @Transactional
    public CrossCityTransfer initiateTransfer(
            Long fromUserId,
            String fromCity,
            String toCity,
            Double amount,
            String transferType,
            Long toUserId,
            Long beneficiaryId,
            String description
    ) {
        User fromUser = userRepository.findById(fromUserId)
                .orElseThrow(() -> new RuntimeException("From user not found"));
        
        if (fromUser.getTimeBalance() < amount) {
            throw new RuntimeException("Insufficient time balance");
        }
        
        if (fromCity.equals(toCity)) {
            throw new RuntimeException("Cross-city transfer requires different cities");
        }
        
        String transferId = generateTransferId();
        
        CrossCityTransfer transfer = new CrossCityTransfer();
        transfer.setTransferId(transferId);
        transfer.setFromCity(fromCity);
        transfer.setToCity(toCity);
        transfer.setFromUser(fromUser);
        transfer.setAmount(amount);
        transfer.setTransferType(transferType);
        transfer.setStatus(CrossCityTransfer.Status.PENDING.name());
        transfer.setDescription(description);
        transfer.setFromBalanceBefore(fromUser.getTimeBalance());
        transfer.setFromBalanceAfter(fromUser.getTimeBalance() - amount);
        
        if (toUserId != null) {
            userRepository.findById(toUserId).ifPresent(transfer::setToUser);
        }
        
        if (beneficiaryId != null) {
            beneficiaryRepository.findById(beneficiaryId).ifPresent(transfer::setBeneficiary);
        }
        
        double exchangeRate = getExchangeRate(fromCity, toCity);
        transfer.setExchangeRate(exchangeRate);
        transfer.setFeeAmount(calculateFee(amount, exchangeRate));
        
        transfer.setInitiatedAt(LocalDateTime.now());
        
        transfer = transferRepository.save(transfer);
        
        fromUser.setTimeBalance(transfer.getFromBalanceAfter());
        userRepository.save(fromUser);
        
        transactionService.recordTransaction(
                fromUser,
                null,
                "CROSS_CITY_TRANSFER_OUT",
                -amount,
                "跨城转出: " + fromCity + " -> " + toCity + ", 交易ID: " + transferId
        );
        
        processTransferAsync(transfer);
        
        return transfer;
    }
    
    @Transactional
    public CrossCityTransfer processTransfer(String transferId) {
        CrossCityTransfer transfer = transferRepository.findByTransferId(transferId)
                .orElseThrow(() -> new RuntimeException("Transfer not found"));
        
        if (!transfer.getStatus().equals(CrossCityTransfer.Status.PENDING.name())) {
            return transfer;
        }
        
        transfer.setStatus(CrossCityTransfer.Status.INITIATED.name());
        transfer.setSubmittedAt(LocalDateTime.now());
        transfer = transferRepository.save(transfer);
        
        String blockchainHash = blockchainService.submitTransfer(transfer);
        transfer.setBlockchainTransactionHash(blockchainHash);
        transfer.setStatus(CrossCityTransfer.Status.CONFIRMING.name());
        transfer.setConfirmedAt(LocalDateTime.now());
        transfer = transferRepository.save(transfer);
        
        String digitalCnyTxId = digitalCNYService.simulateSettlement(transfer);
        transfer.setDigitalCnyTransactionId(digitalCnyTxId);
        transfer.setDigitalCnyStatus("COMPLETED");
        transfer.setStatus(CrossCityTransfer.Status.SETTLING.name());
        transfer.setSettledAt(LocalDateTime.now());
        transfer = transferRepository.save(transfer);
        
        if (transfer.getToUser() != null) {
            User toUser = transfer.getToUser();
            double toAmount = transfer.getAmount() * transfer.getExchangeRate() - transfer.getFeeAmount();
            toAmount = Math.max(0, toAmount);
            
            transfer.setToBalanceBefore(toUser.getTimeBalance());
            transfer.setToBalanceAfter(toUser.getTimeBalance() + toAmount);
            
            toUser.setTimeBalance(transfer.getToBalanceAfter());
            userRepository.save(toUser);
            
            transactionService.recordTransaction(
                    toUser,
                    null,
                    "CROSS_CITY_TRANSFER_IN",
                    toAmount,
                    "跨城转入: " + transfer.getFromCity() + " -> " + transfer.getToCity() + ", 交易ID: " + transfer.getTransferId()
            );
        }
        
        transfer.setStatus(CrossCityTransfer.Status.COMPLETED.name());
        transfer.setCompletedAt(LocalDateTime.now());
        
        return transferRepository.save(transfer);
    }
    
    private void processTransferAsync(CrossCityTransfer transfer) {
        new Thread(() -> {
            try {
                Thread.sleep(1000);
                processTransfer(transfer.getTransferId());
            } catch (InterruptedException e) {
                log.error("Error processing transfer async: {}", e.getMessage());
            }
        }).start();
    }
    
    @Transactional(readOnly = true)
    public Optional<CrossCityTransfer> getTransferById(Long id) {
        return transferRepository.findById(id);
    }
    
    @Transactional(readOnly = true)
    public Optional<CrossCityTransfer> getTransferByTransferId(String transferId) {
        return transferRepository.findByTransferId(transferId);
    }
    
    @Transactional(readOnly = true)
    public List<CrossCityTransfer> getTransfersByUser(Long userId) {
        return transferRepository.findByUserInvolved(userId);
    }
    
    @Transactional(readOnly = true)
    public List<CrossCityTransfer> getTransfersByCity(String city) {
        return transferRepository.findByCity(city);
    }
    
    @Transactional(readOnly = true)
    public List<CrossCityTransfer> getTransfersFromCityToCity(String fromCity, String toCity) {
        return transferRepository.findByFromCityAndToCity(fromCity, toCity);
    }
    
    @Transactional(readOnly = true)
    public Map<String, Object> getCityTransferStats(String city) {
        Map<String, Object> stats = new HashMap<>();
        
        Double outgoingAmount = transferRepository.sumOutgoingAmountByCity(city);
        Double incomingAmount = transferRepository.sumIncomingAmountByCity(city);
        long outgoingCount = transferRepository.countOutgoingTransfersByCity(city);
        long incomingCount = transferRepository.countIncomingTransfersByCity(city);
        
        stats.put("city", city);
        stats.put("outgoingAmount", outgoingAmount != null ? outgoingAmount : 0);
        stats.put("incomingAmount", incomingAmount != null ? incomingAmount : 0);
        stats.put("netFlow", (outgoingAmount != null ? outgoingAmount : 0) - (incomingAmount != null ? incomingAmount : 0));
        stats.put("outgoingCount", outgoingCount);
        stats.put("incomingCount", incomingCount);
        stats.put("totalCount", outgoingCount + incomingCount);
        
        return stats;
    }
    
    @Transactional(readOnly = true)
    public double getExchangeRate(String fromCity, String toCity) {
        String key = fromCity + "-" + toCity;
        return cityExchangeRates.getOrDefault(key, 1.0);
    }
    
    @Transactional(readOnly = true)
    public Map<String, Double> getAllExchangeRates() {
        return new HashMap<>(cityExchangeRates);
    }
    
    private double calculateFee(Double amount, Double exchangeRate) {
        return amount * 0.005;
    }
    
    private String generateTransferId() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = String.format("%04d", new Random().nextInt(10000));
        return "TX-" + timestamp + "-" + random;
    }
    
    @Transactional
    public CrossCityTransfer cancelTransfer(String transferId) {
        CrossCityTransfer transfer = transferRepository.findByTransferId(transferId)
                .orElseThrow(() -> new RuntimeException("Transfer not found"));
        
        if (!Arrays.asList(
                CrossCityTransfer.Status.PENDING.name(),
                CrossCityTransfer.Status.INITIATED.name()
        ).contains(transfer.getStatus())) {
            throw new RuntimeException("Transfer cannot be cancelled");
        }
        
        transfer.setStatus(CrossCityTransfer.Status.CANCELLED.name());
        transfer.setFailureReason("User cancelled");
        
        User fromUser = transfer.getFromUser();
        if (transfer.getFromBalanceBefore() != null) {
            fromUser.setTimeBalance(transfer.getFromBalanceBefore());
            userRepository.save(fromUser);
            
            transactionService.recordTransaction(
                    fromUser,
                    null,
                    "CROSS_CITY_REFUND",
                    transfer.getAmount(),
                    "跨城转账退款: " + transfer.getTransferId()
            );
        }
        
        return transferRepository.save(transfer);
    }
}
