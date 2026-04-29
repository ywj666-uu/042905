package com.timebank.controller;

import com.timebank.common.ApiResponse;
import com.timebank.entity.DynamicRate;
import com.timebank.entity.RateLog;
import com.timebank.service.DynamicRateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rates")
public class DynamicRateController {
    
    @Autowired
    private DynamicRateService dynamicRateService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<DynamicRate>>> getAllActiveRates() {
        List<DynamicRate> rates = dynamicRateService.getAllActiveRates();
        return ResponseEntity.ok(ApiResponse.success(rates));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DynamicRate>> getRateById(@PathVariable Long id) {
        DynamicRate rate = dynamicRateService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(rate));
    }
    
    @GetMapping("/current/{category}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentRate(@PathVariable String category) {
        double rate = dynamicRateService.calculateCurrentRate(category);
        Map<String, Object> result = new HashMap<>();
        result.put("category", category);
        result.put("currentRate", rate);
        result.put("baseRate", 1.0);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<DynamicRate>> createRate(@RequestBody DynamicRate rate) {
        DynamicRate createdRate = dynamicRateService.createRate(rate);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("汇率配置创建成功", createdRate));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DynamicRate>> updateRate(
            @PathVariable Long id,
            @RequestBody DynamicRate rateUpdate) {
        DynamicRate updatedRate = dynamicRateService.updateRate(id, rateUpdate);
        return ResponseEntity.ok(ApiResponse.success("汇率配置更新成功", updatedRate));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRate(@PathVariable Long id) {
        dynamicRateService.deleteRate(id);
        return ResponseEntity.ok(ApiResponse.success("汇率配置已删除", null));
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<DynamicRate>>> getRatesByCategory(@PathVariable String category) {
        List<DynamicRate> rates = dynamicRateService.getRatesByCategory(category);
        return ResponseEntity.ok(ApiResponse.success(rates));
    }
    
    @PostMapping("/adjust/demand")
    public ResponseEntity<ApiResponse<Map<String, Object>>> adjustRateByDemand(
            @RequestParam String category,
            @RequestParam int supplyCount,
            @RequestParam int demandCount) {
        double newRate = dynamicRateService.adjustRateByDemand(category, supplyCount, demandCount);
        Map<String, Object> result = new HashMap<>();
        result.put("category", category);
        result.put("supplyCount", supplyCount);
        result.put("demandCount", demandCount);
        result.put("newRate", newRate);
        return ResponseEntity.ok(ApiResponse.success("汇率已根据供需关系调整", result));
    }
    
    @PostMapping("/adjust/weather")
    public ResponseEntity<ApiResponse<Map<String, Object>>> adjustRateByWeather(
            @RequestParam String category,
            @RequestParam String weatherCondition) {
        double newRate = dynamicRateService.adjustRateByWeather(category, weatherCondition);
        Map<String, Object> result = new HashMap<>();
        result.put("category", category);
        result.put("weatherCondition", weatherCondition);
        result.put("newRate", newRate);
        return ResponseEntity.ok(ApiResponse.success("汇率已根据天气情况调整", result));
    }
    
    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<List<RateLog>>> getRecentLogs(
            @RequestParam(defaultValue = "50") int limit) {
        List<RateLog> logs = dynamicRateService.getRecentRateLogs(limit);
        return ResponseEntity.ok(ApiResponse.success(logs));
    }
    
    @GetMapping("/logs/{category}")
    public ResponseEntity<ApiResponse<List<RateLog>>> getLogsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "24") int hours) {
        List<RateLog> logs = dynamicRateService.getRateLogsByCategory(category, hours);
        return ResponseEntity.ok(ApiResponse.success(logs));
    }
    
    @GetMapping("/info")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRateInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("baseRate", 1.0);
        info.put("minRate", 0.5);
        info.put("maxRate", 3.0);
        info.put("description", "动态时间价值系统：根据供需关系、时间时段、天气情况等因素动态调整服务汇率");
        return ResponseEntity.ok(ApiResponse.success(info));
    }
}
