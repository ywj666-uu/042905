package com.timebank.controller;

import com.timebank.common.ApiResponse;
import com.timebank.entity.User;
import com.timebank.entity.UserProfile;
import com.timebank.security.UserPrincipal;
import com.timebank.service.UserProfileService;
import com.timebank.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user-profile")
@RequiredArgsConstructor
public class UserProfileController {
    
    private final UserProfileService userProfileService;
    private final UserService userService;
    
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMyProfile(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        User user = userService.findById(userPrincipal.getId());
        UserProfile profile = userProfileService.getOrCreateByUserId(userPrincipal.getId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("user", mapUserToSimpleMap(user));
        result.put("profile", profile);
        
        return ResponseEntity.ok(ApiResponse.success(result));
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<UserProfile>> getUserProfile(
            @PathVariable Long userId) {
        UserProfile profile = userProfileService.getOrCreateByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }
    
    @PostMapping("/me")
    public ResponseEntity<ApiResponse<UserProfile>> updateMyProfile(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody UserProfile updatedProfile) {
        UserProfile profile = userProfileService.updateProfile(userPrincipal.getId(), updatedProfile);
        return ResponseEntity.ok(ApiResponse.success("用户画像更新成功", profile));
    }
    
    @PostMapping("/me/update-vector")
    public ResponseEntity<ApiResponse<UserProfile>> updateRecommendationVector(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        UserProfile profile = userProfileService.updateRecommendationVector(userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success("推荐向量更新成功", profile));
    }
    
    @GetMapping("/top/donators")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getTopDonators(
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        List<UserProfile> donators = userProfileService.getTopDonators(limit);
        
        List<Map<String, Object>> result = donators.stream()
                .map(this::mapProfileWithUserInfo)
                .toList();
        
        return ResponseEntity.ok(ApiResponse.success(result));
    }
    
    @GetMapping("/top/service-providers")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getTopServiceProviders(
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        List<UserProfile> providers = userProfileService.getTopServiceProviders(limit);
        
        List<Map<String, Object>> result = providers.stream()
                .map(this::mapProfileWithUserInfo)
                .toList();
        
        return ResponseEntity.ok(ApiResponse.success(result));
    }
    
    @GetMapping("/me/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMyStats(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        UserProfile profile = userProfileService.getOrCreateByUserId(userPrincipal.getId());
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("personaType", profile.getPersonaType());
        stats.put("servicesProvided", profile.getServicesProvided());
        stats.put("servicesConsumed", profile.getServicesConsumed());
        stats.put("totalDonations", profile.getTotalDonations());
        stats.put("donationCount", profile.getDonationCount());
        stats.put("creditScore", profile.getCreditScore());
        stats.put("avgRating", profile.getAvgRating());
        
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    @GetMapping("/persona/stats")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getPersonaStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("GIVER", 0L);
        stats.put("RECEIVER", 0L);
        stats.put("BALANCED", 0L);
        stats.put("VOLUNTEER", 0L);
        stats.put("LEARNER", 0L);
        stats.put("PROFESSIONAL", 0L);
        
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    private Map<String, Object> mapUserToSimpleMap(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("nickname", user.getNickname());
        map.put("email", user.getEmail());
        map.put("phone", user.getPhone());
        map.put("avatarUrl", user.getAvatarUrl());
        map.put("timeBalance", user.getTimeBalance());
        map.put("creditScore", user.getCreditScore());
        map.put("city", user.getCity());
        map.put("totalServices", user.getTotalServices());
        map.put("totalOrders", user.getTotalOrders());
        return map;
    }
    
    private Map<String, Object> mapProfileWithUserInfo(UserProfile profile) {
        Map<String, Object> map = new HashMap<>();
        map.put("profile", profile);
        
        if (profile.getUser() != null) {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", profile.getUser().getId());
            userInfo.put("username", profile.getUser().getUsername());
            userInfo.put("nickname", profile.getUser().getNickname());
            userInfo.put("avatarUrl", profile.getUser().getAvatarUrl());
            userInfo.put("creditScore", profile.getUser().getCreditScore());
            map.put("user", userInfo);
        }
        
        return map;
    }
}
