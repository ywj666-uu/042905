package com.timebank.controller;

import com.timebank.common.ApiResponse;
import com.timebank.entity.OcrRecord;
import com.timebank.security.UserPrincipal;
import com.timebank.service.OcrRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ocr-records")
public class OcrRecordController {
    
    @Autowired
    private OcrRecordService ocrRecordService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<OcrRecord>>> getMyRecords(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<OcrRecord> records = ocrRecordService.getRecordsByUser(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(records));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OcrRecord>> getRecordById(@PathVariable Long id) {
        OcrRecord record = ocrRecordService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(record));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<OcrRecord>> createRecord(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody Map<String, Object> request) {
        String imageUrl = (String) request.get("imageUrl");
        Long orderId = request.get("orderId") != null ? 
            Long.valueOf(request.get("orderId").toString()) : null;
        
        OcrRecord record = ocrRecordService.createRecord(principal.getId(), orderId, imageUrl);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("OCR记录创建成功，正在处理中...", record));
    }
    
    @PostMapping("/{id}/retry")
    public ResponseEntity<ApiResponse<OcrRecord>> retryOcr(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        OcrRecord record = ocrRecordService.retryOcr(id);
        return ResponseEntity.ok(ApiResponse.success("OCR重试成功，正在重新处理...", record));
    }
    
    @PostMapping("/{id}/verify")
    public ResponseEntity<ApiResponse<OcrRecord>> verifyRecord(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal UserPrincipal principal) {
        boolean approved = Boolean.TRUE.equals(request.get("approved"));
        String feedback = (String) request.get("feedback");
        
        OcrRecord record = ocrRecordService.verifyRecord(id, principal.getId(), approved, feedback);
        return ResponseEntity.ok(ApiResponse.success(approved ? "凭证审核通过" : "凭证审核不通过", record));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRecord(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        ocrRecordService.deleteRecord(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("记录已删除", null));
    }
    
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<OcrRecord>>> getPendingRecords() {
        List<OcrRecord> records = ocrRecordService.getPendingRecords();
        return ResponseEntity.ok(ApiResponse.success(records));
    }
    
    @GetMapping("/pending-verification")
    public ResponseEntity<ApiResponse<List<OcrRecord>>> getPendingVerification() {
        List<OcrRecord> records = ocrRecordService.getPendingVerification();
        return ResponseEntity.ok(ApiResponse.success(records));
    }
    
    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<List<OcrRecord>>> getRecordsByOrder(@PathVariable Long orderId) {
        List<OcrRecord> records = ocrRecordService.getRecordsByOrder(orderId);
        return ResponseEntity.ok(ApiResponse.success(records));
    }
    
    @GetMapping("/stats/my")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMyStats(
            @AuthenticationPrincipal UserPrincipal principal) {
        long successCount = ocrRecordService.countSuccessfulByUser(principal.getId());
        long verifiedCount = ocrRecordService.countVerifiedByUser(principal.getId());
        
        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("successCount", successCount);
        stats.put("verifiedCount", verifiedCount);
        
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    @GetMapping("/recent")
    public ResponseEntity<ApiResponse<List<OcrRecord>>> getRecentRecords(
            @RequestParam(defaultValue = "20") int limit) {
        List<OcrRecord> records = ocrRecordService.getRecentRecords(limit);
        return ResponseEntity.ok(ApiResponse.success(records));
    }
    
    @GetMapping("/info")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getOcrInfo() {
        Map<String, Object> info = new java.util.HashMap<>();
        info.put("description", "OCR服务凭证系统：上传服务现场照片，自动识别并生成服务凭证，简化核销流程");
        info.put("supportedFormats", new String[]{"JPG", "PNG", "GIF", "BMP"});
        info.put("maxFileSize", "5MB");
        info.put("features", new String[]{
            "自动识别订单编号",
            "提取服务日期和时间",
            "识别服务地点",
            "检测用户确认签名"
        });
        return ResponseEntity.ok(ApiResponse.success(info));
    }
}
