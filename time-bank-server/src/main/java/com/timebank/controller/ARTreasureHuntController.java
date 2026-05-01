package com.timebank.controller;

import com.timebank.common.ApiResponse;
import com.timebank.entity.ARTreasure;
import com.timebank.entity.ARTreasureHunt;
import com.timebank.security.UserPrincipal;
import com.timebank.service.ARTreasureHuntService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ar-treasure")
@RequiredArgsConstructor
public class ARTreasureHuntController {
    
    private final ARTreasureHuntService treasureHuntService;
    
    @GetMapping("/public/active")
    public ResponseEntity<ApiResponse<List<ARTreasureHunt>>> getActiveHunts(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false, defaultValue = "5.0") Double radiusKm) {
        
        List<ARTreasureHunt> hunts;
        
        if (city != null && !city.isEmpty()) {
            hunts = treasureHuntService.getActiveHuntsInCity(city);
        } else if (latitude != null && longitude != null) {
            hunts = treasureHuntService.getActiveHuntsNearby(latitude, longitude, radiusKm);
        } else {
            hunts = treasureHuntService.getActiveHuntsInCity(null);
        }
        
        return ResponseEntity.ok(ApiResponse.success(hunts));
    }
    
    @GetMapping("/public/{huntId}")
    public ResponseEntity<ApiResponse<ARTreasureHunt>> getHuntById(@PathVariable Long huntId) {
        return treasureHuntService.getHuntById(huntId)
                .map(hunt -> ResponseEntity.ok(ApiResponse.success(hunt)))
                .orElse(ResponseEntity.ok(ApiResponse.error("活动不存在")));
    }
    
    @GetMapping("/public/{huntId}/treasures")
    public ResponseEntity<ApiResponse<List<ARTreasure>>> getHuntTreasures(@PathVariable Long huntId) {
        List<ARTreasure> treasures = treasureHuntService.getVisibleTreasures(huntId);
        return ResponseEntity.ok(ApiResponse.success(treasures));
    }
    
    @GetMapping("/public/{huntId}/treasures/nearby")
    public ResponseEntity<ApiResponse<List<ARTreasure>>> getNearbyTreasures(
            @PathVariable Long huntId,
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(required = false, defaultValue = "200.0") Double radiusMeters) {
        
        List<ARTreasure> treasures = treasureHuntService.getTreasuresNearby(huntId, latitude, longitude, radiusMeters);
        return ResponseEntity.ok(ApiResponse.success(treasures));
    }
    
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<ARTreasureHunt>> createDonationHunt(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody Map<String, Object> request) {
        
        ARTreasureHunt hunt = treasureHuntService.createDonationHunt(
                userPrincipal.getId(),
                (String) request.get("city"),
                request.get("centerLatitude") instanceof Number ? ((Number) request.get("centerLatitude")).doubleValue() : null,
                request.get("centerLongitude") instanceof Number ? ((Number) request.get("centerLongitude")).doubleValue() : null,
                (String) request.getOrDefault("donationType", "ITEM"),
                (String) request.get("itemName"),
                (String) request.get("itemDescription"),
                (String) request.get("itemImageUrl"),
                request.get("pickupLatitude") instanceof Number ? ((Number) request.get("pickupLatitude")).doubleValue() : null,
                request.get("pickupLongitude") instanceof Number ? ((Number) request.get("pickupLongitude")).doubleValue() : null,
                (String) request.get("pickupAddress"),
                request.get("beneficiaryId") instanceof Number ? ((Number) request.get("beneficiaryId")).longValue() : null
        );
        
        return ResponseEntity.ok(ApiResponse.success("寻宝活动创建成功", hunt));
    }
    
    @PostMapping("/{huntId}/activate")
    public ResponseEntity<ApiResponse<ARTreasureHunt>> activateHunt(@PathVariable Long huntId) {
        ARTreasureHunt hunt = treasureHuntService.activateHunt(huntId);
        return ResponseEntity.ok(ApiResponse.success("活动已激活", hunt));
    }
    
    @PostMapping("/{huntId}/pause")
    public ResponseEntity<ApiResponse<ARTreasureHunt>> pauseHunt(@PathVariable Long huntId) {
        ARTreasureHunt hunt = treasureHuntService.pauseHunt(huntId);
        return ResponseEntity.ok(ApiResponse.success("活动已暂停", hunt));
    }
    
    @PostMapping("/{huntId}/complete")
    public ResponseEntity<ApiResponse<ARTreasureHunt>> completeHunt(@PathVariable Long huntId) {
        ARTreasureHunt hunt = treasureHuntService.completeHunt(huntId);
        return ResponseEntity.ok(ApiResponse.success("活动已完成", hunt));
    }
    
    @PostMapping("/treasure/{treasureId}/discover")
    public ResponseEntity<ApiResponse<Map<String, Object>>> discoverTreasure(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long treasureId,
            @RequestBody Map<String, Object> request) {
        
        Double latitude = request.get("latitude") instanceof Number ? ((Number) request.get("latitude")).doubleValue() : null;
        Double longitude = request.get("longitude") instanceof Number ? ((Number) request.get("longitude")).doubleValue() : null;
        
        if (latitude == null || longitude == null) {
            return ResponseEntity.ok(ApiResponse.error("请提供位置信息"));
        }
        
        Map<String, Object> result = treasureHuntService.discoverTreasure(
                treasureId,
                userPrincipal.getId(),
                latitude,
                longitude
        );
        
        if (Boolean.TRUE.equals(result.get("found"))) {
            return ResponseEntity.ok(ApiResponse.success("恭喜！你发现了宝藏！", result));
        } else {
            return ResponseEntity.ok(ApiResponse.success("还没有发现宝藏，继续探索吧！", result));
        }
    }
    
    @PostMapping("/{huntId}/treasure/next")
    public ResponseEntity<ApiResponse<ARTreasure>> revealNextTreasure(
            @PathVariable Long huntId,
            @RequestParam Integer currentOrder) {
        
        ARTreasure treasure = treasureHuntService.revealNextTreasure(huntId, currentOrder);
        
        if (treasure != null) {
            return ResponseEntity.ok(ApiResponse.success("下一个宝藏已解锁", treasure));
        } else {
            return ResponseEntity.ok(ApiResponse.error("没有更多宝藏了"));
        }
    }
    
    @GetMapping("/me/created")
    public ResponseEntity<ApiResponse<List<ARTreasureHunt>>> getMyCreatedHunts(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<ARTreasureHunt> hunts = treasureHuntService.getHuntsByCreator(userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(hunts));
    }
    
    @GetMapping("/me/found-treasures")
    public ResponseEntity<ApiResponse<List<ARTreasure>>> getMyFoundTreasures(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<ARTreasure> treasures = treasureHuntService.getFoundTreasuresByUser(userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(treasures));
    }
    
    @GetMapping("/public/status/info")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSystemInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("arEnabled", true);
        info.put("webxrSupported", true);
        info.put("treasureTypes", ARTreasure.TreasureType.values());
        info.put("rarities", ARTreasure.Rarity.values());
        info.put("huntStatuses", ARTreasureHunt.Status.values());
        info.put("huntTypes", ARTreasureHunt.HuntType.values());
        
        return ResponseEntity.ok(ApiResponse.success(info));
    }
}
