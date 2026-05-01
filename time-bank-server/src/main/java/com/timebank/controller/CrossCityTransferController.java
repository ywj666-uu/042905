package com.timebank.controller;

import com.timebank.common.ApiResponse;
import com.timebank.entity.CrossCityTransfer;
import com.timebank.security.UserPrincipal;
import com.timebank.service.CrossCityTransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cross-city")
@RequiredArgsConstructor
public class CrossCityTransferController {
    
    private final CrossCityTransferService transferService;
    
    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<CrossCityTransfer>> initiateTransfer(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody Map<String, Object> request) {
        
        CrossCityTransfer transfer = transferService.initiateTransfer(
                userPrincipal.getId(),
                (String) request.get("fromCity"),
                (String) request.get("toCity"),
                request.get("amount") instanceof Number ? ((Number) request.get("amount")).doubleValue() : null,
                (String) request.getOrDefault("transferType", "TIME_COIN_TRANSFER"),
                request.get("toUserId") instanceof Number ? ((Number) request.get("toUserId")).longValue() : null,
                request.get("beneficiaryId") instanceof Number ? ((Number) request.get("beneficiaryId")).longValue() : null,
                (String) request.get("description")
        );
        
        return ResponseEntity.ok(ApiResponse.success("跨城转账已发起", transfer));
    }
    
    @GetMapping("/transfer/{transferId}")
    public ResponseEntity<ApiResponse<CrossCityTransfer>> getTransferByTransferId(
            @PathVariable String transferId) {
        
        return transferService.getTransferByTransferId(transferId)
                .map(transfer -> ResponseEntity.ok(ApiResponse.success(transfer)))
                .orElse(ResponseEntity.ok(ApiResponse.error("转账记录不存在")));
    }
    
    @GetMapping("/transfer/id/{id}")
    public ResponseEntity<ApiResponse<CrossCityTransfer>> getTransferById(@PathVariable Long id) {
        return transferService.getTransferById(id)
                .map(transfer -> ResponseEntity.ok(ApiResponse.success(transfer)))
                .orElse(ResponseEntity.ok(ApiResponse.error("转账记录不存在")));
    }
    
    @GetMapping("/me/transfers")
    public ResponseEntity<ApiResponse<List<CrossCityTransfer>>> getMyTransfers(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(required = false) String status) {
        
        List<CrossCityTransfer> transfers = transferService.getTransfersByUser(userPrincipal.getId());
        
        if (status != null && !status.isEmpty()) {
            transfers = transfers.stream()
                    .filter(t -> status.equals(t.getStatus()))
                    .toList();
        }
        
        return ResponseEntity.ok(ApiResponse.success(transfers));
    }
    
    @GetMapping("/public/city/{city}/transfers")
    public ResponseEntity<ApiResponse<List<CrossCityTransfer>>> getCityTransfers(
            @PathVariable String city) {
        List<CrossCityTransfer> transfers = transferService.getTransfersByCity(city);
        return ResponseEntity.ok(ApiResponse.success(transfers));
    }
    
    @GetMapping("/public/city/{city}/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCityStats(
            @PathVariable String city) {
        Map<String, Object> stats = transferService.getCityTransferStats(city);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    @GetMapping("/public/exchange-rates")
    public ResponseEntity<ApiResponse<Map<String, Double>>> getExchangeRates() {
        Map<String, Double> rates = transferService.getAllExchangeRates();
        return ResponseEntity.ok(ApiResponse.success(rates));
    }
    
    @GetMapping("/public/exchange-rate/{fromCity}/{toCity}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getExchangeRate(
            @PathVariable String fromCity,
            @PathVariable String toCity) {
        
        double rate = transferService.getExchangeRate(fromCity, toCity);
        
        Map<String, Object> result = new HashMap<>();
        result.put("fromCity", fromCity);
        result.put("toCity", toCity);
        result.put("exchangeRate", rate);
        result.put("description", String.format("1 %s时间币 = %.4f %s时间币", fromCity, rate, toCity));
        
        return ResponseEntity.ok(ApiResponse.success(result));
    }
    
    @PostMapping("/transfer/{transferId}/cancel")
    public ResponseEntity<ApiResponse<CrossCityTransfer>> cancelTransfer(
            @PathVariable String transferId) {
        try {
            CrossCityTransfer transfer = transferService.cancelTransfer(transferId);
            return ResponseEntity.ok(ApiResponse.success("转账已取消", transfer));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/public/cities")
    public ResponseEntity<ApiResponse<List<Map<String, String>>>> getSupportedCities() {
        List<Map<String, String>> cities = List.of(
                createCityMap("北京", "BEIJING", "BJ"),
                createCityMap("上海", "SHANGHAI", "SH"),
                createCityMap("广州", "GUANGZHOU", "GZ"),
                createCityMap("深圳", "SHENZHEN", "SZ"),
                createCityMap("杭州", "HANGZHOU", "HZ"),
                createCityMap("南京", "NANJING", "NJ"),
                createCityMap("成都", "CHENGDU", "CD"),
                createCityMap("武汉", "WUHAN", "WH"),
                createCityMap("西安", "XI'AN", "XA"),
                createCityMap("重庆", "CHONGQING", "CQ")
        );
        
        return ResponseEntity.ok(ApiResponse.success(cities));
    }
    
    @GetMapping("/public/transfer-types")
    public ResponseEntity<ApiResponse<List<Map<String, String>>>> getTransferTypes() {
        List<Map<String, String>> types = List.of(
                createTypeMap("TIME_COIN_TRANSFER", "时间币转账", "普通时间币跨城转账"),
                createTypeMap("TIME_COIN_EXCHANGE", "时间币兑换", "不同城市时间币兑换"),
                createTypeMap("DONATION_TRANSFER", "捐赠转账", "捐赠跨城市转账"),
                createTypeMap("SERVICE_PAYMENT", "服务支付", "跨城市服务支付"),
                createTypeMap("CROSS_CITY_SETTLEMENT", "跨城结算", "批量跨城市结算")
        );
        
        return ResponseEntity.ok(ApiResponse.success(types));
    }
    
    private Map<String, String> createCityMap(String name, String code, String shortCode) {
        Map<String, String> map = new HashMap<>();
        map.put("name", name);
        map.put("code", code);
        map.put("shortCode", shortCode);
        return map;
    }
    
    private Map<String, String> createTypeMap(String value, String label, String description) {
        Map<String, String> map = new HashMap<>();
        map.put("value", value);
        map.put("label", label);
        map.put("description", description);
        return map;
    }
}
