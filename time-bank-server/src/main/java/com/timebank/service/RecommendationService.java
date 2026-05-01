package com.timebank.service;

import com.timebank.common.BusinessConstants;
import com.timebank.entity.Recommendation;
import com.timebank.entity.User;
import com.timebank.entity.UserProfile;
import com.timebank.repository.RecommendationRepository;
import com.timebank.repository.UserRepository;
import com.timebank.service.recommendation.RecommendationGenerator;
import com.timebank.service.recommendation.RecommendationWeightsConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationService {
    
    private final RecommendationRepository recommendationRepository;
    private final UserProfileService userProfileService;
    private final UserRepository userRepository;
    private final RecommendationGenerator recommendationGenerator;
    private final RecommendationWeightsConfig weightsConfig;
    
    @Transactional(readOnly = true)
    public List<Recommendation> getPersonalizedRecommendations(Long userId) {
        return getPersonalizedRecommendations(userId, weightsConfig.getDefaultRecommendationCount());
    }
    
    @Transactional(readOnly = true)
    public List<Recommendation> getPersonalizedRecommendations(Long userId, int limit) {
        return userRepository.findById(userId)
                .map(user -> {
                    List<Recommendation> recent = recommendationRepository.findRecentRecommendations(
                            userId,
                            LocalDateTime.now().minusDays(BusinessConstants.RecommendationDefaults.CACHE_DAYS)
                    );
                    
                    if (!recent.isEmpty() && recent.size() >= limit) {
                        log.info("Returning cached recommendations for user {}", userId);
                        return recent.stream().limit(limit).toList();
                    }
                    
                    log.info("Generating new recommendations for user {}", userId);
                    return generateRecommendations(userId, limit);
                })
                .orElseGet(() -> {
                    log.warn("User not found for recommendations: {}", userId);
                    return Collections.emptyList();
                });
    }
    
    @Transactional(readOnly = true)
    public List<Recommendation> getRecommendationsByType(
            Long userId,
            Recommendation.RecommendationType type,
            int limit
    ) {
        return userRepository.findById(userId)
                .map(user -> recommendationRepository
                        .findByUserIdAndRecommendationTypeOrderByScoreDesc(userId, type.name())
                        .stream()
                        .limit(limit)
                        .toList())
                .orElse(Collections.emptyList());
    }
    
    @Transactional
    public List<Recommendation> generateRecommendations(Long userId) {
        return generateRecommendations(userId, weightsConfig.getDefaultRecommendationCount());
    }
    
    @Transactional
    public List<Recommendation> generateRecommendations(Long userId, int limit) {
        return userRepository.findById(userId)
                .map(user -> {
                    UserProfile profile = userProfileService.getOrCreateByUserId(userId);
                    List<Recommendation> recommendations = recommendationGenerator.generateAllStrategies(userId, profile);
                    
                    List<Recommendation> topRecommendations = recommendations.stream()
                            .limit(limit * 2)
                            .toList();
                    
                    return recommendationRepository.saveAll(topRecommendations);
                })
                .orElseGet(() -> {
                    log.warn("User not found for recommendations: {}", userId);
                    return Collections.emptyList();
                });
    }
    
    private <T> List<Recommendation> generateByStrategyType(
            Long userId,
            int limit,
            String strategyType
    ) {
        return userRepository.findById(userId)
                .map(user -> {
                    UserProfile profile = userProfileService.getOrCreateByUserId(userId);
                    List<Recommendation> recs = recommendationGenerator.generateByType(userId, profile, strategyType);
                    return recs.stream().limit(limit).toList();
                })
                .orElse(Collections.emptyList());
    }
    
    public List<Recommendation> generateServiceRecommendations(Long userId) {
        return generateServiceRecommendations(userId, weightsConfig.getDefaultRecommendationCount());
    }
    
    public List<Recommendation> generateServiceRecommendations(Long userId, int limit) {
        return generateByStrategyType(userId, limit, "SERVICE");
    }
    
    public List<Recommendation> generateBeneficiaryRecommendations(Long userId) {
        return generateBeneficiaryRecommendations(userId, weightsConfig.getDefaultRecommendationCount());
    }
    
    public List<Recommendation> generateBeneficiaryRecommendations(Long userId, int limit) {
        return generateByStrategyType(userId, limit, "BENEFICIARY");
    }
    
    public List<Recommendation> generateSkillFusionRecommendations(Long userId) {
        return generateSkillFusionRecommendations(userId, weightsConfig.getDefaultRecommendationCount());
    }
    
    public List<Recommendation> generateSkillFusionRecommendations(Long userId, int limit) {
        return generateByStrategyType(userId, limit, "SKILL_FUSION");
    }
    
    public List<Recommendation> generateFutureTaskRecommendations(Long userId) {
        return generateFutureTaskRecommendations(userId, weightsConfig.getDefaultRecommendationCount());
    }
    
    public List<Recommendation> generateFutureTaskRecommendations(Long userId, int limit) {
        return generateByStrategyType(userId, limit, "FUTURE_TASK");
    }
    
    @Transactional
    public Optional<Recommendation> markAsDisplayed(Long recommendationId) {
        return recommendationRepository.findById(recommendationId)
                .map(rec -> {
                    rec.setIsDisplayed(true);
                    rec.setDisplayedAt(LocalDateTime.now());
                    return recommendationRepository.save(rec);
                });
    }
    
    @Transactional
    public Optional<Recommendation> markAsClicked(Long recommendationId) {
        return recommendationRepository.findById(recommendationId)
                .map(rec -> {
                    rec.setIsClicked(true);
                    rec.setClickedAt(LocalDateTime.now());
                    return recommendationRepository.save(rec);
                });
    }
    
    @Transactional
    public Optional<Recommendation> markAsInteracted(Long recommendationId) {
        return recommendationRepository.findById(recommendationId)
                .map(rec -> {
                    rec.setIsInteracted(true);
                    rec.setInteractedAt(LocalDateTime.now());
                    return recommendationRepository.save(rec);
                });
    }
    
    public RecommendationWeightsConfig getWeightsConfig() {
        return weightsConfig;
    }
}
