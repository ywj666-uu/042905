package com.timebank.controller;

import com.timebank.common.ApiResponse;
import com.timebank.entity.Recommendation;
import com.timebank.security.UserPrincipal;
import com.timebank.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {
    
    private final RecommendationService recommendationService;
    
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<Recommendation>>> getMyRecommendations(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(required = false) String type,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        
        List<Recommendation> recommendations;
        
        if (type != null && !type.isEmpty()) {
            try {
                Recommendation.RecommendationType recType = Recommendation.RecommendationType.valueOf(type.toUpperCase());
                recommendations = recommendationService.getRecommendationsByType(userPrincipal.getId(), recType, limit);
            } catch (IllegalArgumentException e) {
                recommendations = recommendationService.getPersonalizedRecommendations(userPrincipal.getId(), limit);
            }
        } else {
            recommendations = recommendationService.getPersonalizedRecommendations(userPrincipal.getId(), limit);
        }
        
        return ResponseEntity.ok(ApiResponse.success(recommendations));
    }
    
    @GetMapping("/me/services")
    public ResponseEntity<ApiResponse<List<Recommendation>>> getServiceRecommendations(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        
        List<Recommendation> recommendations = recommendationService.generateServiceRecommendations(userPrincipal.getId(), limit);
        return ResponseEntity.ok(ApiResponse.success(recommendations));
    }
    
    @GetMapping("/me/beneficiaries")
    public ResponseEntity<ApiResponse<List<Recommendation>>> getBeneficiaryRecommendations(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        
        List<Recommendation> recommendations = recommendationService.generateBeneficiaryRecommendations(userPrincipal.getId(), limit);
        return ResponseEntity.ok(ApiResponse.success(recommendations));
    }
    
    @GetMapping("/me/skill-fusion")
    public ResponseEntity<ApiResponse<List<Recommendation>>> getSkillFusionRecommendations(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        
        List<Recommendation> recommendations = recommendationService.generateSkillFusionRecommendations(userPrincipal.getId(), limit);
        return ResponseEntity.ok(ApiResponse.success(recommendations));
    }
    
    @GetMapping("/me/future-tasks")
    public ResponseEntity<ApiResponse<List<Recommendation>>> getFutureTaskRecommendations(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        
        List<Recommendation> recommendations = recommendationService.generateFutureTaskRecommendations(userPrincipal.getId(), limit);
        return ResponseEntity.ok(ApiResponse.success(recommendations));
    }
    
    @PostMapping("/me/generate")
    public ResponseEntity<ApiResponse<List<Recommendation>>> generateRecommendations(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(required = false, defaultValue = "20") Integer limit) {
        
        List<Recommendation> recommendations = recommendationService.generateRecommendations(userPrincipal.getId(), limit);
        return ResponseEntity.ok(ApiResponse.success("推荐生成成功", recommendations));
    }
    
    @PostMapping("/{id}/displayed")
    public ResponseEntity<ApiResponse<Recommendation>> markAsDisplayed(
            @PathVariable Long id) {
        return recommendationService.markAsDisplayed(id)
                .map(rec -> ResponseEntity.ok(ApiResponse.success("标记为已显示", rec)))
                .orElse(ResponseEntity.ok(ApiResponse.error("推荐记录不存在")));
    }
    
    @PostMapping("/{id}/clicked")
    public ResponseEntity<ApiResponse<Recommendation>> markAsClicked(
            @PathVariable Long id) {
        return recommendationService.markAsClicked(id)
                .map(rec -> ResponseEntity.ok(ApiResponse.success("标记为已点击", rec)))
                .orElse(ResponseEntity.ok(ApiResponse.error("推荐记录不存在")));
    }
    
    @PostMapping("/{id}/interacted")
    public ResponseEntity<ApiResponse<Recommendation>> markAsInteracted(
            @PathVariable Long id) {
        return recommendationService.markAsInteracted(id)
                .map(rec -> ResponseEntity.ok(ApiResponse.success("标记为已交互", rec)))
                .orElse(ResponseEntity.ok(ApiResponse.error("推荐记录不存在")));
    }
    
    @GetMapping("/me/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMyRecommendationStats(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        List<Recommendation> allRecs = recommendationService.getPersonalizedRecommendations(userPrincipal.getId(), 100);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRecommendations", allRecs.size());
        stats.put("displayedCount", allRecs.stream().filter(r -> r.getIsDisplayed() != null && r.getIsDisplayed()).count());
        stats.put("clickedCount", allRecs.stream().filter(r -> r.getIsClicked() != null && r.getIsClicked()).count());
        stats.put("interactedCount", allRecs.stream().filter(r -> r.getIsInteracted() != null && r.getIsInteracted()).count());
        
        double clickRate = stats.get("displayedCount") != null && (long) stats.get("displayedCount") > 0 
                ? (double) (long) stats.get("clickedCount") / (long) stats.get("displayedCount") * 100 
                : 0.0;
        stats.put("clickRate", String.format("%.2f%%", clickRate));
        
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    @GetMapping("/types")
    public ResponseEntity<ApiResponse<List<Map<String, String>>>> getRecommendationTypes() {
        List<Map<String, String>> types = List.of(
                createTypeMap("PERSONALIZED", "个性化推荐", "基于您的行为和偏好"),
                createTypeMap("TRENDING", "热门推荐", "当前最受欢迎的内容"),
                createTypeMap("SIMILAR", "相似推荐", "与您历史兴趣相似"),
                createTypeMap("COLLABORATIVE", "协同过滤", "基于相似用户的推荐"),
                createTypeMap("AI_PREDICTED", "AI预测", "基于AI的需求预测"),
                createTypeMap("DONATION", "捐赠推荐", "推荐需要帮助的受助对象"),
                createTypeMap("SERVICE", "服务推荐", "推荐您可能需要的服务"),
                createTypeMap("BENEFICIARY", "受助对象推荐", "推荐需要捐赠的受助对象"),
                createTypeMap("SKILL_FUSION", "技能融合推荐", "推荐技能融合任务"),
                createTypeMap("FUTURE_TASK", "未来任务推荐", "推荐未来预约任务")
        );
        
        return ResponseEntity.ok(ApiResponse.success(types));
    }
    
    private Map<String, String> createTypeMap(String value, String label, String description) {
        Map<String, String> map = new HashMap<>();
        map.put("value", value);
        map.put("label", label);
        map.put("description", description);
        return map;
    }
}
