package com.timebank.controller;

import com.timebank.common.ApiResponse;
import com.timebank.entity.Beneficiary;
import com.timebank.entity.Donation;
import com.timebank.security.UserPrincipal;
import com.timebank.service.DonationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/donations")
public class DonationController {
    
    @Autowired
    private DonationService donationService;
    
    @GetMapping("/public")
    public ResponseEntity<ApiResponse<List<Donation>>> getPublicDonations() {
        List<Donation> donations = donationService.getPublicCompletedDonations();
        return ResponseEntity.ok(ApiResponse.success(donations));
    }
    
    @GetMapping("/recent")
    public ResponseEntity<ApiResponse<List<Donation>>> getRecentDonations(
            @RequestParam(defaultValue = "10") int limit) {
        List<Donation> donations = donationService.getRecentCompletedDonations(limit);
        return ResponseEntity.ok(ApiResponse.success(donations));
    }
    
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<Donation>>> getMyDonations(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<Donation> donations = donationService.getDonationsByDonor(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(donations));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Donation>> getDonationById(@PathVariable Long id) {
        Donation donation = donationService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(donation));
    }
    
    @PostMapping("/time")
    public ResponseEntity<ApiResponse<Donation>> createTimeDonation(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody Map<String, Object> request) {
        Double timeAmount = request.get("timeAmount") != null ? 
            Double.valueOf(request.get("timeAmount").toString()) : null;
        Long beneficiaryId = request.get("beneficiaryId") != null ? 
            Long.valueOf(request.get("beneficiaryId").toString()) : null;
        String beneficiaryType = (String) request.get("beneficiaryType");
        String beneficiaryName = (String) request.get("beneficiaryName");
        String message = (String) request.get("message");
        Boolean anonymous = (Boolean) request.get("anonymous");
        
        Donation donation = donationService.createTimeDonation(
            principal.getId(),
            timeAmount,
            beneficiaryId,
            beneficiaryType,
            beneficiaryName,
            message,
            anonymous
        );
        
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("时间币捐赠成功", donation));
    }
    
    @PostMapping("/item")
    public ResponseEntity<ApiResponse<Donation>> createItemDonation(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody Map<String, Object> request) {
        String itemName = (String) request.get("itemName");
        String itemDescription = (String) request.get("itemDescription");
        String itemImageUrl = (String) request.get("itemImageUrl");
        String itemCondition = (String) request.get("itemCondition");
        Long beneficiaryId = request.get("beneficiaryId") != null ? 
            Long.valueOf(request.get("beneficiaryId").toString()) : null;
        String beneficiaryType = (String) request.get("beneficiaryType");
        String beneficiaryName = (String) request.get("beneficiaryName");
        String message = (String) request.get("message");
        Boolean anonymous = (Boolean) request.get("anonymous");
        String pickupLocation = (String) request.get("pickupLocation");
        LocalDateTime pickupTime = request.get("pickupTime") != null ? 
            LocalDateTime.parse(request.get("pickupTime").toString()) : null;
        
        Donation donation = donationService.createItemDonation(
            principal.getId(),
            itemName,
            itemDescription,
            itemImageUrl,
            itemCondition,
            beneficiaryId,
            beneficiaryType,
            beneficiaryName,
            message,
            anonymous,
            pickupLocation,
            pickupTime
        );
        
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("物品捐赠创建成功", donation));
    }
    
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<Donation>> approveDonation(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        Donation donation = donationService.approveDonation(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("捐赠审核通过", donation));
    }
    
    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<Donation>> rejectDonation(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserPrincipal principal) {
        String reason = request.get("reason");
        Donation donation = donationService.rejectDonation(id, principal.getId(), reason);
        return ResponseEntity.ok(ApiResponse.success("捐赠审核不通过", donation));
    }
    
    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<Donation>> completeItemDonation(@PathVariable Long id) {
        Donation donation = donationService.completeItemDonation(id);
        return ResponseEntity.ok(ApiResponse.success("物品捐赠已完成", donation));
    }
    
    @PostMapping("/{id}/feedback")
    public ResponseEntity<ApiResponse<Donation>> updateFeedback(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        String feedback = request.get("feedback");
        Donation donation = donationService.updateBeneficiaryFeedback(id, feedback);
        return ResponseEntity.ok(ApiResponse.success("反馈已更新", donation));
    }
    
    @GetMapping("/pending-approval")
    public ResponseEntity<ApiResponse<List<Donation>>> getPendingApproval() {
        List<Donation> donations = donationService.getPendingApproval();
        return ResponseEntity.ok(ApiResponse.success(donations));
    }
    
    @GetMapping("/beneficiaries")
    public ResponseEntity<ApiResponse<List<Beneficiary>>> getBeneficiaries() {
        List<Beneficiary> beneficiaries = donationService.getAllActiveBeneficiaries();
        return ResponseEntity.ok(ApiResponse.success(beneficiaries));
    }
    
    @GetMapping("/beneficiaries/featured")
    public ResponseEntity<ApiResponse<List<Beneficiary>>> getFeaturedBeneficiaries() {
        List<Beneficiary> beneficiaries = donationService.getFeaturedBeneficiaries();
        return ResponseEntity.ok(ApiResponse.success(beneficiaries));
    }
    
    @GetMapping("/beneficiaries/{id}")
    public ResponseEntity<ApiResponse<Beneficiary>> getBeneficiaryById(@PathVariable Long id) {
        Beneficiary beneficiary = donationService.findBeneficiaryById(id);
        return ResponseEntity.ok(ApiResponse.success(beneficiary));
    }
    
    @GetMapping("/beneficiaries/type/{type}")
    public ResponseEntity<ApiResponse<List<Beneficiary>>> getBeneficiariesByType(@PathVariable String type) {
        List<Beneficiary> beneficiaries = donationService.getBeneficiariesByType(type);
        return ResponseEntity.ok(ApiResponse.success(beneficiaries));
    }
    
    @PostMapping("/beneficiaries")
    public ResponseEntity<ApiResponse<Beneficiary>> createBeneficiary(@RequestBody Beneficiary beneficiary) {
        Beneficiary created = donationService.createBeneficiary(beneficiary);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("受助对象创建成功", created));
    }
    
    @PutMapping("/beneficiaries/{id}")
    public ResponseEntity<ApiResponse<Beneficiary>> updateBeneficiary(
            @PathVariable Long id,
            @RequestBody Beneficiary beneficiary) {
        Beneficiary updated = donationService.updateBeneficiary(id, beneficiary);
        return ResponseEntity.ok(ApiResponse.success("受助对象更新成功", updated));
    }
    
    @DeleteMapping("/beneficiaries/{id}")
    public ResponseEntity<ApiResponse<Void>> deactivateBeneficiary(@PathVariable Long id) {
        donationService.deactivateBeneficiary(id);
        return ResponseEntity.ok(ApiResponse.success("受助对象已停用", null));
    }
    
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDonationStats() {
        Double totalTime = donationService.getTotalTimeDonated();
        Long totalCount = donationService.getTotalDonationsCount();
        Long activeBeneficiaries = donationService.getActiveBeneficiariesCount();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalTimeDonated", totalTime);
        stats.put("totalDonationsCount", totalCount);
        stats.put("activeBeneficiariesCount", activeBeneficiaries);
        
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    @GetMapping("/beneficiary-types")
    public ResponseEntity<ApiResponse<List<String>>> getBeneficiaryTypes() {
        List<String> types = donationService.getAllBeneficiaryTypeList();
        return ResponseEntity.ok(ApiResponse.success(types));
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Donation>>> searchDonations(@RequestParam String keyword) {
        List<Donation> donations = donationService.searchDonations(keyword);
        return ResponseEntity.ok(ApiResponse.success(donations));
    }
}
