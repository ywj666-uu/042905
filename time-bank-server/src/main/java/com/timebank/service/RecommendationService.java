package com.timebank.service;

import com.timebank.entity.Recommendation;
import com.timebank.entity.User;
import com.timebank.entity.UserProfile;
import com.timebank.repository.RecommendationRepository;
import com.timebank.repository.UserRepository;
import com.timebank.service.recommendation.RecommendationGenerator;
import com.timebank.service.recommendation.ServiceRecommendationStrategy;
import com.timebank.service.recommendation.BeneficiaryRecommendationStrategy;
import com.timebank.service.recommendation.SkillFusionRecommendationStrategy;
import com.timebank.service.recommendation.FutureTaskRecommendationStrategy;
import com.timebank.service.recommendation.RecommendationWeightsConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationService {
    
    private final RecommendationRepository recommendationRepository;
    private final UserProfileService userProfileService;
    private final UserRepository userRepository;
    private final RecommendationGenerator recommendationGenerator;
    private final ServiceRecommendationStrategy serviceStrategy;
    private final BeneficiaryRecommendationStrategy beneficiaryStrategy;
    private final SkillFusionRecommendationStrategy skillFusionStrategy;
    private final FutureTaskRecommendationStrategy futureTaskStrategy;
    private final RecommendationWeightsConfig weightsConfig;
    
    @Transactional(readOnly = true)
    public List<Recommendation> getPersonalizedRecommendations(Long userId) {
        return getPersonalizedRecommendations(userId, weightsConfig.getDefaultRecommendationCount());
    }
    
    @Transactional(readOnly = true)
    public List<Recommendation> getPersonalizedRecommendations(Long userId, int limit) {
        try {
            List<Recommendation> recent = recommendationRepository.findRecentRecommendations(
                    userId,
                    java.time.LocalDateTime.now().minusDays(7)
            );
            
            if (!recent.isEmpty() && recent.size() >= limit) {
                log.info("Returning cached recommendations for user {}", userId);
                return recent.stream()
                        .limit(limit)
                        .toList();
            }
            
            log.info("Generating new recommendations for user {}", userId);
            return generateRecommendations(userId, limit);
            
        } catch (Exception e) {
            log.error("Error getting personalized recommendations for user {}: {}", userId, e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Transactional(readOnly = true)
    public List<Recommendation> getRecommendationsByType(Long userId, Recommendation.RecommendationType type, int limit) {
        try {
            return recommendationRepository.findByUserIdAndRecommendationTypeOrderByScoreDesc(userId, type.name())
                    .stream()
                    .limit(limit)
                    .toList();
        } catch (Exception e) {
            log.error("Error getting recommendations by type for user {}: {}", userId, e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Transactional
    public List<Recommendation> generateRecommendations(Long userId) {
        return generateRecommendations(userId, weightsConfig.getDefaultRecommendationCount());
    }
    
    @Transactional
    public List<Recommendation> generateRecommendations(Long userId, int limit) {
        try {
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                log.warn("User not found for recommendations: {}", userId);
                return new ArrayList<>();
            }
            
            UserProfile profile = userProfileService.getOrCreateByUserId(userId);
            
            List<Recommendation> recommendations = recommendationGenerator.generateAllStrategies(userId, profile);
            
            List<Recommendation> topRecommendations = recommendations.stream()
                    .limit(limit * 2)
                    .toList();
            
            return recommendationRepository.saveAll(topRecommendations);
            
        } catch (Exception e) {
            log.error("Error generating recommendations for user {}: {}", userId, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    public List<Recommendation> generateServiceRecommendations(Long userId) {
        return generateServiceRecommendations(userId, weightsConfig.getDefaultRecommendationCount());
    }
    
    public List<Recommendation> generateServiceRecommendations(Long userId, int limit) {
        try {
            UserProfile profile = userProfileService.getOrCreateByUserId(userId);
            List<Recommendation> recs = recommendationGenerator.generateForStrategy(serviceStrategy, userId, profile);
            return recs.stream().limit(limit).toList();
        } catch (Exception e) {
            log.error("Error generating service recommendations: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    public List<Recommendation> generateBeneficiaryRecommendations(Long userId) {
        return generateBeneficiaryRecommendations(userId, weightsConfig.getDefaultRecommendationCount());
    }
    
    public List<Recommendation> generateBeneficiaryRecommendations(Long userId, int limit) {
        try {
            UserProfile profile = userProfileService.getOrCreateByUserId(userId);
            List<Recommendation> recs = recommendationGenerator.generateForStrategy(beneficiaryStrategy, userId, profile);
            return recs.stream().limit(limit).toList();
        } catch (Exception e) {
            log.error("Error generating beneficiary recommendations: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    public List<Recommendation> generateSkillFusionRecommendations(Long userId) {
        return generateSkillFusionRecommendations(userId, weightsConfig.getDefaultRecommendationCount());
    }
    
    public List<Recommendation> generateSkillFusionRecommendations(Long userId, int limit) {
        try {
            UserProfile profile = userProfileService.getOrCreateByUserId(userId);
            List<Recommendation> recs = recommendationGenerator.generateForStrategy(skillFusionStrategy, userId, profile);
            return recs.stream().limit(limit).toList();
        } catch (Exception e) {
            log.error("Error generating skill fusion recommendations: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    public List<Recommendation> generateFutureTaskRecommendations(Long userId) {
        return generateFutureTaskRecommendations(userId, weightsConfig.getDefaultRecommendationCount());
    }
    
    public List<Recommendation> generateFutureTaskRecommendations(Long userId, int limit) {
        try {
            UserProfile profile = userProfileService.getOrCreateByUserId(userId);
            List<Recommendation> recs = recommendationGenerator.generateForStrategy(futureTaskStrategy, userId, profile);
            return recs.stream().limit(limit).toList();
        } catch (Exception e) {
            log.error("Error generating future task recommendations: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Transactional
    public Recommendation markAsDisplayed(Long recommendationId) {
        try {
            Optional<Recommendation> recOpt = recommendationRepository.findById(recommendationId);
            if (recOpt.isPresent()) {
                Recommendation rec = recOpt.get();
                rec.setIsDisplayed(true);
                rec.setDisplayedAt(java.time.LocalDateTime.now());
                return recommendationRepository.save(rec);
            }
            return null;
        } catch (Exception e) {
            log.error("Error marking recommendation as displayed: {}", e.getMessage());
            return null;
        }
    }
    
    @Transactional
    public Recommendation markAsClicked(Long recommendationId) {
        try {
            Optional<Recommendation> recOpt = recommendationRepository.findById(recommendationId);
            if (recOpt.isPresent()) {
                Recommendation rec = recOpt.get();
                rec.setIsClicked(true);
                rec.setClickedAt(java.time.LocalDateTime.now());
                return recommendationRepository.save(rec);
            }
            return null;
        } catch (Exception e) {
            log.error("Error marking recommendation as clicked: {}", e.getMessage());
            return null;
        }
    }
    
    @Transactional
    public Recommendation markAsInteracted(Long recommendationId) {
        try {
            Optional<Recommendation> recOpt = recommendationRepository.findById(recommendationId);
            if (recOpt.isPresent()) {
                Recommendation rec = recOpt.get();
                rec.setIsInteracted(true);
                rec.setInteractedAt(java.time.LocalDateTime.now());
                return recommendationRepository.save(rec);
            }
            return null;
        } catch (Exception e) {
            log.error("Error marking recommendation as interacted: {}", e.getMessage());
            return null;
        }
    }
    
    public RecommendationWeightsConfig getWeightsConfig() {
        return weightsConfig;
    }
}
