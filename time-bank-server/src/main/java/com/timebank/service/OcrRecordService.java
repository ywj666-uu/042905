package com.timebank.service;

import com.timebank.entity.OcrRecord;
import com.timebank.entity.Order;
import com.timebank.entity.User;
import com.timebank.exception.ResourceNotFoundException;
import com.timebank.repository.OcrRecordRepository;
import com.timebank.repository.OrderRepository;
import com.timebank.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class OcrRecordService {
    
    private static final Logger logger = LoggerFactory.getLogger(OcrRecordService.class);
    
    @Autowired
    private OcrRecordRepository ocrRecordRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private UserService userService;
    
    @Transactional
    public OcrRecord createRecord(Long userId, Long orderId, String imageUrl) {
        User user = userService.findById(userId);
        
        OcrRecord record = new OcrRecord();
        record.setUser(user);
        record.setImageUrl(imageUrl);
        record.setStatus("pending");
        record.setVerificationStatus("pending");
        record.setOcrEngine("simple");
        
        if (orderId != null) {
            Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("订单不存在，ID: " + orderId));
            record.setOrder(order);
        }
        
        OcrRecord savedRecord = ocrRecordRepository.save(record);
        
        processOcrAsync(savedRecord);
        
        return savedRecord;
    }
    
    private void processOcrAsync(OcrRecord record) {
        try {
            String extractedText = simulateOcrExtraction(record.getImageUrl());
            record.setExtractedText(extractedText);
            record.setStatus("success");
            record.setConfidence(0.85);
            
            String recognizedContent = extractRelevantInfo(extractedText);
            record.setRecognizedContent(recognizedContent);
            
            ocrRecordRepository.save(record);
            
            logger.info("OCR处理完成，记录ID: {}", record.getId());
        } catch (Exception e) {
            logger.error("OCR处理失败", e);
            record.setStatus("failed");
            record.setErrorMessage(e.getMessage());
            ocrRecordRepository.save(record);
        }
    }
    
    private String simulateOcrExtraction(String imageUrl) {
        StringBuilder sb = new StringBuilder();
        sb.append("服务凭证\n");
        sb.append("================\n");
        sb.append("订单编号: ").append(UUID.randomUUID().toString().substring(0, 8)).append("\n");
        sb.append("服务日期: ").append(LocalDateTime.now().toLocalDate()).append("\n");
        sb.append("服务时间: ").append(LocalDateTime.now().getHour()).append(":").append(String.format("%02d", LocalDateTime.now().getMinute())).append("\n");
        sb.append("服务地点: 北京市朝阳区\n");
        sb.append("服务内容: 代取快递\n");
        sb.append("服务人员确认: 已完成\n");
        sb.append("用户确认: 已确认\n");
        return sb.toString();
    }
    
    private String extractRelevantInfo(String text) {
        StringBuilder info = new StringBuilder();
        
        Pattern orderPattern = Pattern.compile("订单编号[:：]\\s*(\\S+)");
        Matcher orderMatcher = orderPattern.matcher(text);
        if (orderMatcher.find()) {
            info.append("订单编号: ").append(orderMatcher.group(1)).append(";");
        }
        
        Pattern datePattern = Pattern.compile("服务日期[:：]\\s*(\\S+)");
        Matcher dateMatcher = datePattern.matcher(text);
        if (dateMatcher.find()) {
            info.append("服务日期: ").append(dateMatcher.group(1)).append(";");
        }
        
        Pattern locationPattern = Pattern.compile("服务地点[:：]\\s*(\\S+)");
        Matcher locationMatcher = locationPattern.matcher(text);
        if (locationMatcher.find()) {
            info.append("服务地点: ").append(locationMatcher.group(1)).append(";");
        }
        
        Pattern confirmPattern = Pattern.compile("用户确认[:：]\\s*(\\S+)");
        Matcher confirmMatcher = confirmPattern.matcher(text);
        if (confirmMatcher.find()) {
            info.append("用户确认: ").append(confirmMatcher.group(1)).append(";");
        }
        
        return info.toString();
    }
    
    public OcrRecord findById(Long id) {
        return ocrRecordRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("OCR记录不存在，ID: " + id));
    }
    
    public List<OcrRecord> getRecordsByUser(Long userId) {
        User user = userService.findById(userId);
        return ocrRecordRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    public List<OcrRecord> getRecordsByOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("订单不存在，ID: " + orderId));
        return ocrRecordRepository.findByOrderOrderByCreatedAtDesc(order);
    }
    
    public List<OcrRecord> getPendingRecords() {
        return ocrRecordRepository.findPendingRecords();
    }
    
    public List<OcrRecord> getPendingVerification() {
        return ocrRecordRepository.findPendingVerification();
    }
    
    @Transactional
    public OcrRecord verifyRecord(Long recordId, Long verifierId, boolean approved, String feedback) {
        OcrRecord record = findById(recordId);
        
        if (!"success".equals(record.getStatus())) {
            throw new RuntimeException("只有OCR处理成功的记录才能审核");
        }
        
        if (!"pending".equals(record.getVerificationStatus())) {
            throw new RuntimeException("该记录已审核过");
        }
        
        User verifier = userService.findById(verifierId);
        record.setVerifiedBy(verifier);
        record.setVerifiedAt(LocalDateTime.now());
        record.setVerificationStatus(approved ? "verified" : "rejected");
        record.setVerificationResult(feedback);
        
        return ocrRecordRepository.save(record);
    }
    
    @Transactional
    public OcrRecord retryOcr(Long recordId) {
        OcrRecord record = findById(recordId);
        
        if (!"failed".equals(record.getStatus())) {
            throw new RuntimeException("只有处理失败的记录才能重试");
        }
        
        record.setStatus("pending");
        record.setErrorMessage(null);
        OcrRecord savedRecord = ocrRecordRepository.save(record);
        
        processOcrAsync(savedRecord);
        
        return savedRecord;
    }
    
    @Transactional
    public void deleteRecord(Long recordId, Long userId) {
        OcrRecord record = findById(recordId);
        
        if (!record.getUser().getId().equals(userId)) {
            throw new RuntimeException("无权删除此记录");
        }
        
        ocrRecordRepository.deleteById(recordId);
    }
    
    public long countSuccessfulByUser(Long userId) {
        User user = userService.findById(userId);
        return ocrRecordRepository.countSuccessfulByUser(user);
    }
    
    public long countVerifiedByUser(Long userId) {
        User user = userService.findById(userId);
        return ocrRecordRepository.countVerifiedByUser(user);
    }
    
    public List<OcrRecord> getRecentRecords(int limit) {
        return ocrRecordRepository.findRecentRecords(limit);
    }
}
