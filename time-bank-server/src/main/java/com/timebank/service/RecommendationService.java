package com.timebank.service;

import com.timebank.entity.*;
import com.timebank.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationService {
    
    private final RecommendationRepository recommendationRepository;
    private final UserProfileService userProfileService;
    private final ServiceRepository serviceRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final DonationRepository donationRepository;
    private final SkillFusionTaskRepository skillFusionTaskRepository;
    private final FutureTaskRepository futureTaskRepository;
    private final UserRepository userRepository;
    
    @Value("${user-profile.recommendation-count:5}")
    private int recommendationCount;
    
    @Transactional(readOnly = true)
    public List<Recommendation> getPersonalizedRecommendations(Long userId) {
        List<Recommendation> recent = recommendationRepository.findRecentRecommendations(
                userId, 
                java.time.LocalDateTime.now().minusDays(7)
        );
        
        if (recent.isEmpty() || recent.size() < recommendationCount) {
            return generateRecommendations(userId);
        }
        
        return recent.stream()
                .limit(recommendationCount)
                .toList();
    }
    
    @Transactional
    public List<Recommendation> generateRecommendations(Long userId) {
        UserProfile profile = userProfileService.getOrCreateByUserId(userId);
        List<Recommendation> recommendations = new ArrayList<>();
        
        recommendations.addAll(generateServiceRecommendations(userId, profile));
        recommendations.addAll(generateBeneficiaryRecommendations(userId, profile));
        recommendations.addAll(generateSkillFusionRecommendations(userId, profile));
        recommendations.addAll(generateFutureTaskRecommendations(userId, profile));
        
        recommendations.sort(Comparator.comparingDouble(Recommendation::getScore).reversed());
        
        List<Recommendation> topRecommendations = recommendations.stream()
                .limit(recommendationCount * 2)
                .toList();
        
        return recommendationRepository.saveAll(topRecommendations);
    }
    
    private List<Recommendation> generateServiceRecommendations(Long userId, UserProfile profile) {
        List<Recommendation> recommendations = new ArrayList<>();
        
        List<Service> trendingServices = serviceRepository.findByStatusOrderByViewCountDesc("available");
        
        for (Service service : trendingServices) {
            if (service.getProvider().getId().equals(userId)) {
                continue;
            }
            
            double score = calculateServiceScore(service, profile);
            
            if (score > 0.3) {
                Recommendation rec = createRecommendation(
                        userId,
                        Recommendation.RecommendationType.SERVICE,
                        Recommendation.TargetType.SERVICE,
                        service.getId(),
                        service.getTitle(),
                        service.getDescription(),
                        service.getCategory(),
                        service.getTimePrice(),
                        service.getLocation(),
                        null,
                        score,
                        buildServiceReasons(service, profile)
                );
                recommendations.add(rec);
            }
        }
        
        return recommendations;
    }
    
    private List<Recommendation> generateBeneficiaryRecommendations(Long userId, UserProfile profile) {
        List<Recommendation> recommendations = new ArrayList<>();
        
        List<Beneficiary> activeBeneficiaries = beneficiaryRepository.findByActiveTrueOrderByPriorityDesc();
        
        for (Beneficiary beneficiary : activeBeneficiaries) {
            double score = calculateBeneficiaryScore(beneficiary, profile);
            
            if (score > 0.4) {
                Recommendation rec = createRecommendation(
                        userId,
                        Recommendation.RecommendationType.DONATION,
                        Recommendation.TargetType.BENEFICIARY,
                        beneficiary.getId(),
                        beneficiary.getName(),
                        beneficiary.getDescription(),
                        beneficiary.getType(),
                        null,
                        beneficiary.getAddress(),
                        beneficiary.getImageUrl(),
                        score,
                        buildBeneficiaryReasons(beneficiary, profile)
                );
                recommendations.add(rec);
            }
        }
        
        return recommendations;
    }
    
    private List<Recommendation> generateSkillFusionRecommendations(Long userId, UserProfile profile) {
        List<Recommendation> recommendations = new ArrayList<>();
        
        List<SkillFusionTask> recruitingTasks = skillFusionTaskRepository.findByStatusOrderByCreatedAtDesc("recruiting");
        
        for (SkillFusionTask task : recruitingTasks) {
            if (task.getPublisher().getId().equals(userId)) {
                continue;
            }
            
            double score = calculateSkillFusionScore(task, profile);
            
            if (score > 0.5) {
                Recommendation rec = createRecommendation(
                        userId,
                        Recommendation.RecommendationType.COLLABORATIVE,
                        Recommendation.TargetType.SKILL_FUSION,
                        task.getId(),
                        task.getTitle(),
                        task.getDescription(),
                        null,
                        task.getTotalReward(),
                        task.getLocation(),
                        null,
                        score,
                        buildSkillFusionReasons(task, profile)
                );
                recommendations.add(rec);
            }
        }
        
        return recommendations;
    }
    
    private List<Recommendation> generateFutureTaskRecommendations(Long userId, UserProfile profile) {
        List<Recommendation> recommendations = new ArrayList<>();
        
        List<FutureTask> futureTasks = futureTaskRepository.findByStatusOrderByTargetDateAsc("open");
        
        for (FutureTask task : futureTasks) {
            if (task.getPublisher().getId().equals(userId)) {
                continue;
            }
            
            double score = calculateFutureTaskScore(task, profile);
            
            if (score > 0.4) {
                Recommendation rec = createRecommendation(
                        userId,
                        Recommendation.RecommendationType.AI_PREDICTED,
                        Recommendation.TargetType.FUTURE_TASK,
                        task.getId(),
                        task.getTitle(),
                        task.getDescription(),
                        task.getCategory(),
                        task.getEstimatedTimeReward(),
                        task.getLocation(),
                        null,
                        score,
                        buildFutureTaskReasons(task, profile)
                );
                recommendations.add(rec);
            }
        }
        
        return recommendations;
    }
    
    private double calculateServiceScore(Service service, UserProfile profile) {
        double score = 0.0;
        
        if (profile.getPreferredCategoriesJson() != null && 
            profile.getPreferredCategoriesJson().contains(service.getCategory())) {
            score += 0.3;
        }
        
        if (service.getViewCount() != null && service.getViewCount() > 10) {
            score += 0.1;
        }
        
        if (service.getTimePrice() != null && 
            service.getTimePrice() >= profile.getPriceRangeMin() &&
            service.getTimePrice() <= profile.getPriceRangeMax()) {
            score += 0.2;
        }
        
        if (profile.getLocationPreference() != null && 
            service.getLocation() != null &&
            service.getLocation().contains(profile.getLocationPreference())) {
            score += 0.2;
        }
        
        score += 0.2 * (Math.random() * 0.5 + 0.5);
        
        return Math.min(1.0, score);
    }
    
    private double calculateBeneficiaryScore(Beneficiary beneficiary, UserProfile profile) {
        double score = 0.0;
        
        if (Boolean.TRUE.equals(beneficiary.getFeatured())) {
            score += 0.2;
        }
        
        score += 0.1 * beneficiary.getPriority();
        
        if (profile.getTotalDonations() > 0) {
            score += 0.2;
        }
        
        if (beneficiary.getNeedsDescription() != null && 
            profile.getInterestsJson() != null &&
            !profile.getInterestsJson().isEmpty() &&
            !profile.getInterestsJson().equals("[]")) {
            score += 0.1;
        }
        
        score += 0.2 * (Math.random() * 0.5 + 0.5);
        
        return Math.min(1.0, score);
    }
    
    private double calculateSkillFusionScore(SkillFusionTask task, UserProfile profile) {
        double score = 0.0;
        
        if (profile.getSkillsJson() != null && !profile.getSkillsJson().equals("[]")) {
            score += 0.3;
        }
        
        if (task.canJoin()) {
            score += 0.2;
        }
        
        if (task.getTotalReward() > 10) {
            score += 0.2;
        }
        
        if (profile.getLocationPreference() != null && 
            task.getLocation() != null &&
            task.getLocation().contains(profile.getLocationPreference())) {
            score += 0.1;
        }
        
        score += 0.2 * (Math.random() * 0.5 + 0.5);
        
        return Math.min(1.0, score);
    }
    
    private double calculateFutureTaskScore(FutureTask task, UserProfile profile) {
        double score = 0.0;
        
        if (profile.getInterestsJson() != null && 
            profile.getInterestsJson().contains(task.getCategory())) {
            score += 0.3;
        }
        
        if (task.getEstimatedTimeReward() != null && task.getEstimatedTimeReward() > 5) {
            score += 0.2;
        }
        
        if (task.getTargetDate() != null && 
            task.getTargetDate().isBefore(java.time.LocalDateTime.now().plusDays(30))) {
            score += 0.1;
        }
        
        score += 0.3 * (Math.random() * 0.5 + 0.5);
        
        return Math.min(1.0, score);
    }
    
    private Recommendation createRecommendation(
            Long userId,
            Recommendation.RecommendationType recType,
            Recommendation.TargetType targetType,
            Long targetId,
            String title,
            String description,
            String category,
            Double price,
            String location,
            String imageUrl,
            Double score,
            String reasonsJson
    ) {
        User user = userRepository.getReferenceById(userId);
        
        Recommendation rec = new Recommendation();
        rec.setUser(user);
        rec.setRecommendationType(recType.name());
        rec.setTargetType(targetType.name());
        rec.setTargetId(targetId);
        rec.setTargetTitle(title);
        rec.setTargetDescription(description);
        rec.setTargetCategory(category);
        rec.setTargetPrice(price);
        rec.setTargetLocation(location);
        rec.setTargetImageUrl(imageUrl);
        rec.setScore(score);
        rec.setReasonsJson(reasonsJson);
        rec.setAiGenerated(true);
        rec.setAiModelUsed("rule-based-v1");
        
        return rec;
    }
    
    private String buildServiceReasons(Service service, UserProfile profile) {
        List<String> reasons = new ArrayList<>();
        
        if (profile.getPreferredCategoriesJson() != null && 
            profile.getPreferredCategoriesJson().contains(service.getCategory())) {
            reasons.add("符合您的兴趣类别偏好");
        }
        
        if (service.getViewCount() != null && service.getViewCount() > 10) {
            reasons.add("这是一个热门服务");
        }
        
        if (service.getTimePrice() != null && 
            service.getTimePrice() >= profile.getPriceRangeMin() &&
            service.getTimePrice() <= profile.getPriceRangeMax()) {
            reasons.add("价格在您的预算范围内");
        }
        
        if (reasons.isEmpty()) {
            reasons.add("我们认为这个服务可能适合您");
        }
        
        return String.join("; ", reasons);
    }
    
    private String buildBeneficiaryReasons(Beneficiary beneficiary, UserProfile profile) {
        List<String> reasons = new ArrayList<>();
        
        if (Boolean.TRUE.equals(beneficiary.getFeatured())) {
            reasons.add("这是推荐的重点帮助对象");
        }
        
        if (beneficiary.getPriority() > 0) {
            reasons.add("需求优先级较高");
        }
        
        if (profile.getTotalDonations() > 0) {
            reasons.add("感谢您的爱心，我们为您精选了需要帮助的群体");
        }
        
        if (reasons.isEmpty()) {
            reasons.add("您的帮助将非常有意义");
        }
        
        return String.join("; ", reasons);
    }
    
    private String buildSkillFusionReasons(SkillFusionTask task, UserProfile profile) {
        List<String> reasons = new ArrayList<>();
        
        if (task.canJoin()) {
            reasons.add("任务正在招募成员");
        }
        
        if (task.getTotalReward() > 10) {
            reasons.add("奖励丰厚");
        }
        
        if (profile.getSkillsJson() != null && !profile.getSkillsJson().equals("[]")) {
            reasons.add("您的技能可能适合这个任务");
        }
        
        if (reasons.isEmpty()) {
            reasons.add("这是一个有趣的协作机会");
        }
        
        return String.join("; ", reasons);
    }
    
    private String buildFutureTaskReasons(FutureTask task, UserProfile profile) {
        List<String> reasons = new ArrayList<>();
        
        if (task.getEstimatedTimeReward() != null && task.getEstimatedTimeReward() > 5) {
            reasons.add("预估奖励丰富");
        }
        
        if (task.getTargetDate() != null) {
            reasons.add("任务日期: " + task.getTargetDate().toLocalDate().toString());
        }
        
        if (reasons.isEmpty()) {
            reasons.add("这是一个值得关注的未来机会");
        }
        
        return String.join("; ", reasons);
    }
    
    @Transactional
    public void markAsDisplayed(Long recommendationId) {
        recommendationRepository.findById(recommendationId).ifPresent(rec -> {
            rec.setIsDisplayed(true);
            rec.setDisplayedAt(java.time.LocalDateTime.now());
            recommendationRepository.save(rec);
        });
    }
    
    @Transactional
    public void markAsClicked(Long recommendationId) {
        recommendationRepository.findById(recommendationId).ifPresent(rec -> {
            rec.setIsClicked(true);
            rec.setClickedAt(java.time.LocalDateTime.now());
            recommendationRepository.save(rec);
        });
    }
    
    @Transactional
    public void markAsInteracted(Long recommendationId) {
        recommendationRepository.findById(recommendationId).ifPresent(rec -> {
            rec.setIsInteracted(true);
            rec.setInteractedAt(java.time.LocalDateTime.now());
            recommendationRepository.save(rec);
        });
    }
}
