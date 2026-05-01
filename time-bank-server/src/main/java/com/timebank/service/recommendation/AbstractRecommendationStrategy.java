package com.timebank.service.recommendation;

import com.timebank.entity.Recommendation;
import com.timebank.entity.User;
import com.timebank.entity.UserProfile;
import com.timebank.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Slf4j
public abstract class AbstractRecommendationStrategy<T> implements RecommendationStrategy<T> {
    
    @Autowired
    protected RecommendationWeightsConfig weightsConfig;
    
    @Autowired
    protected UserRepository userRepository;
    
    protected final Random random = new Random();
    
    protected abstract Long getProviderId(T candidate);
    
    protected abstract String getCandidateTitle(T candidate);
    
    protected abstract String getCandidateDescription(T candidate);
    
    protected abstract String getCandidateCategory(T candidate);
    
    protected abstract Double getCandidatePrice(T candidate);
    
    protected abstract String getCandidateLocation(T candidate);
    
    protected abstract String getCandidateImageUrl(T candidate);
    
    @Override
    public boolean shouldFilter(Long userId, T candidate) {
        try {
            Long providerId = getProviderId(candidate);
            return providerId != null && providerId.equals(userId);
        } catch (Exception e) {
            log.warn("Error checking filter for candidate: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public double getScoreThreshold() {
        return weightsConfig.getBaseScoreThreshold();
    }
    
    protected double addRandomFactor(double baseScore) {
        try {
            double randomFactor = weightsConfig.getRandomFactorMin() +
                    random.nextDouble() * (weightsConfig.getRandomFactorMax() - weightsConfig.getRandomFactorMin());
            double randomContribution = weightsConfig.getRandomWeight() * randomFactor;
            return Math.min(1.0, baseScore + randomContribution);
        } catch (Exception e) {
            log.warn("Error adding random factor: {}", e.getMessage());
            return Math.min(1.0, baseScore + 0.1);
        }
    }
    
    protected boolean isNullOrEmpty(String str) {
        return str == null || str.isEmpty() || str.equals("[]") || str.equals("{}");
    }
    
    protected boolean containsCategory(String categoriesJson, String category) {
        if (isNullOrEmpty(categoriesJson) || category == null) {
            return false;
        }
        return categoriesJson.contains(category);
    }
    
    protected boolean isLocationMatch(String userLocation, String targetLocation) {
        if (isNullOrEmpty(userLocation) || isNullOrEmpty(targetLocation)) {
            return false;
        }
        return targetLocation.contains(userLocation);
    }
    
    @Override
    public Recommendation buildRecommendation(Long userId, T candidate, double score, String reasons) {
        try {
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                log.warn("User not found for recommendation: {}", userId);
                return null;
            }
            
            User user = userOpt.get();
            
            Recommendation rec = new Recommendation();
            rec.setUser(user);
            rec.setRecommendationType(getRecommendationType().name());
            rec.setTargetType(getTargetType().name());
            rec.setScore(score);
            rec.setReasonsJson(reasons);
            rec.setAiGenerated(true);
            rec.setAiModelUsed("strategy-based-v2");
            
            try {
                Long targetId = extractTargetId(candidate);
                if (targetId != null) {
                    rec.setTargetId(targetId);
                }
            } catch (Exception e) {
                log.warn("Could not extract target ID: {}", e.getMessage());
            }
            
            try {
                String title = getCandidateTitle(candidate);
                if (title != null) {
                    rec.setTargetTitle(title);
                }
            } catch (Exception e) {
                log.warn("Could not extract title: {}", e.getMessage());
            }
            
            try {
                String description = getCandidateDescription(candidate);
                if (description != null) {
                    rec.setTargetDescription(description);
                }
            } catch (Exception e) {
                log.warn("Could not extract description: {}", e.getMessage());
            }
            
            try {
                String category = getCandidateCategory(candidate);
                if (category != null) {
                    rec.setTargetCategory(category);
                }
            } catch (Exception e) {
                log.warn("Could not extract category: {}", e.getMessage());
            }
            
            try {
                Double price = getCandidatePrice(candidate);
                if (price != null) {
                    rec.setTargetPrice(price);
                }
            } catch (Exception e) {
                log.warn("Could not extract price: {}", e.getMessage());
            }
            
            try {
                String location = getCandidateLocation(candidate);
                if (location != null) {
                    rec.setTargetLocation(location);
                }
            } catch (Exception e) {
                log.warn("Could not extract location: {}", e.getMessage());
            }
            
            try {
                String imageUrl = getCandidateImageUrl(candidate);
                if (imageUrl != null) {
                    rec.setTargetImageUrl(imageUrl);
                }
            } catch (Exception e) {
                log.warn("Could not extract image URL: {}", e.getMessage());
            }
            
            return rec;
            
        } catch (Exception e) {
            log.error("Error building recommendation: {}", e.getMessage(), e);
            return null;
        }
    }
    
    protected Long extractTargetId(T candidate) {
        return null;
    }
    
    protected List<String> buildReasonList() {
        return new ArrayList<>();
    }
    
    protected String joinReasons(List<String> reasons) {
        if (reasons.isEmpty()) {
            return "我们认为这个内容可能适合您";
        }
        return String.join("; ", reasons);
    }
}
