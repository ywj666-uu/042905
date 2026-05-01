package com.timebank.service.recommendation;

import com.timebank.common.BusinessConstants;
import com.timebank.entity.Recommendation;
import com.timebank.entity.User;
import com.timebank.entity.UserProfile;
import com.timebank.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

@Slf4j
public abstract class BaseRecommendationStrategy<T> {
    
    protected final UserRepository userRepository;
    protected final RecommendationWeightsConfig weightsConfig;
    protected final Random random = new Random();
    
    protected BaseRecommendationStrategy(
            UserRepository userRepository,
            RecommendationWeightsConfig weightsConfig) {
        this.userRepository = Objects.requireNonNull(userRepository);
        this.weightsConfig = Objects.requireNonNull(weightsConfig);
    }
    
    public abstract String getStrategyType();
    
    public abstract Recommendation.RecommendationType getRecommendationType();
    
    public abstract Recommendation.TargetType getTargetType();
    
    protected abstract List<T> fetchCandidates(Long userId, UserProfile profile);
    
    protected abstract double calculateScore(T candidate, UserProfile profile);
    
    protected abstract List<String> buildReasons(T candidate, UserProfile profile);
    
    protected abstract Long extractTargetId(T candidate);
    
    protected abstract String extractTitle(T candidate);
    
    protected Long getProviderId(T candidate) {
        return null;
    }
    
    protected String extractDescription(T candidate) {
        return null;
    }
    
    protected String extractCategory(T candidate) {
        return null;
    }
    
    protected Double extractPrice(T candidate) {
        return null;
    }
    
    protected String extractLocation(T candidate) {
        return null;
    }
    
    protected String extractImageUrl(T candidate) {
        return null;
    }
    
    protected Predicate<T> getFilterPredicate(Long userId) {
        return candidate -> {
            Long providerId = getProviderId(candidate);
            return providerId == null || !providerId.equals(userId);
        };
    }
    
    protected double getScoreThreshold() {
        return weightsConfig.getBaseScoreThreshold();
    }
    
    protected int getMaxRecommendations() {
        return 10;
    }
    
    protected Optional<Double> safeGet(Double value) {
        return Optional.ofNullable(value);
    }
    
    protected Optional<Integer> safeGet(Integer value) {
        return Optional.ofNullable(value);
    }
    
    protected <V> V safeOrDefault(V value, V defaultValue) {
        return value != null ? value : defaultValue;
    }
    
    protected boolean safeEquals(String a, String b) {
        return Objects.equals(a, b);
    }
    
    protected boolean safeContains(String text, String keyword) {
        return text != null && keyword != null && text.contains(keyword);
    }
    
    protected boolean isNullOrEmpty(String str) {
        return str == null || str.isEmpty() || str.equals("[]") || str.equals("{}");
    }
    
    protected double addRandomFactor(double baseScore) {
        double factor = weightsConfig.getRandomFactorMin() +
                random.nextDouble() * (weightsConfig.getRandomFactorMax() - weightsConfig.getRandomFactorMin());
        double contribution = weightsConfig.getRandomWeight() * factor;
        return Math.min(1.0, baseScore + contribution);
    }
    
    protected String joinReasons(List<String> reasons) {
        if (reasons == null || reasons.isEmpty()) {
            return "我们认为这个内容可能适合您";
        }
        return String.join("; ", reasons);
    }
    
    public final List<Recommendation> generate(Long userId, UserProfile profile) {
        Objects.requireNonNull(userId, "userId cannot be null");
        Objects.requireNonNull(profile, "profile cannot be null");
        
        List<Recommendation> result = new ArrayList<>();
        
        try {
            List<T> candidates = fetchCandidates(userId, profile);
            if (candidates == null || candidates.isEmpty()) {
                log.debug("No candidates found for strategy: {}", getStrategyType());
                return result;
            }
            
            Predicate<T> filter = getFilterPredicate(userId);
            double threshold = getScoreThreshold();
            
            for (T candidate : candidates) {
                if (!filter.test(candidate)) {
                    continue;
                }
                
                double score = calculateScore(candidate, profile);
                if (score < threshold) {
                    continue;
                }
                
                List<String> reasons = buildReasons(candidate, profile);
                Recommendation rec = buildRecommendation(userId, candidate, score, reasons);
                
                if (rec != null) {
                    result.add(rec);
                }
            }
            
            result.sort(Comparator.comparingDouble(Recommendation::getScore).reversed());
            
            int maxCount = Math.min(result.size(), getMaxRecommendations());
            result = result.subList(0, maxCount);
            
            log.info("Generated {} recommendations using strategy: {}", result.size(), getStrategyType());
            
        } catch (Exception e) {
            log.error("Error generating recommendations with strategy {}: {}", 
                    getStrategyType(), e.getMessage(), e);
        }
        
        return result;
    }
    
    private Recommendation buildRecommendation(
            Long userId,
            T candidate,
            double score,
            List<String> reasons) {
        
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
        rec.setReasonsJson(joinReasons(reasons));
        rec.setAiGenerated(true);
        rec.setAiModelUsed("strategy-based-v3");
        
        Optional.ofNullable(extractTargetId(candidate)).ifPresent(rec::setTargetId);
        Optional.ofNullable(extractTitle(candidate)).ifPresent(rec::setTargetTitle);
        Optional.ofNullable(extractDescription(candidate)).ifPresent(rec::setTargetDescription);
        Optional.ofNullable(extractCategory(candidate)).ifPresent(rec::setTargetCategory);
        Optional.ofNullable(extractPrice(candidate)).ifPresent(rec::setTargetPrice);
        Optional.ofNullable(extractLocation(candidate)).ifPresent(rec::setTargetLocation);
        Optional.ofNullable(extractImageUrl(candidate)).ifPresent(rec::setTargetImageUrl);
        
        return rec;
    }
}
