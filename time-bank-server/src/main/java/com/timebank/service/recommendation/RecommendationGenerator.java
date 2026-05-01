package com.timebank.service.recommendation;

import com.timebank.common.BusinessConstants;
import com.timebank.entity.Recommendation;
import com.timebank.entity.UserProfile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class RecommendationGenerator {
    
    private final List<BaseRecommendationStrategy<?>> strategies;
    private final RecommendationWeightsConfig weightsConfig;
    
    public <T> List<Recommendation> generateForStrategy(
            BaseRecommendationStrategy<T> strategy,
            Long userId,
            UserProfile profile
    ) {
        Objects.requireNonNull(userId, "userId cannot be null");
        Objects.requireNonNull(profile, "profile cannot be null");
        Objects.requireNonNull(strategy, "strategy cannot be null");
        
        return strategy.generate(userId, profile);
    }
    
    public List<Recommendation> generateAllStrategies(Long userId, UserProfile profile) {
        Objects.requireNonNull(userId, "userId cannot be null");
        Objects.requireNonNull(profile, "profile cannot be null");
        
        List<Recommendation> allRecommendations = new ArrayList<>();
        
        for (BaseRecommendationStrategy<?> strategy : strategies) {
            try {
                List<Recommendation> strategyRecs = strategy.generate(userId, profile);
                allRecommendations.addAll(strategyRecs);
            } catch (Exception e) {
                log.error("Error with strategy {}: {}", strategy.getStrategyType(), e.getMessage());
            }
        }
        
        allRecommendations.sort(Comparator.comparingDouble(Recommendation::getScore).reversed());
        
        int maxCount = Math.min(allRecommendations.size(), 
                weightsConfig.getDefaultRecommendationCount() * 2);
        return allRecommendations.subList(0, maxCount);
    }
    
    @SuppressWarnings("unchecked")
    public <T> List<Recommendation> generateByType(
            Long userId,
            UserProfile profile,
            String strategyType
    ) {
        Objects.requireNonNull(userId, "userId cannot be null");
        Objects.requireNonNull(profile, "profile cannot be null");
        Objects.requireNonNull(strategyType, "strategyType cannot be null");
        
        Optional<BaseRecommendationStrategy<?>> strategyOpt = strategies.stream()
                .filter(s -> strategyType.equals(s.getStrategyType()))
                .findFirst();
        
        if (strategyOpt.isEmpty()) {
            log.warn("No strategy found for type: {}", strategyType);
            return Collections.emptyList();
        }
        
        return ((BaseRecommendationStrategy<T>) strategyOpt.get()).generate(userId, profile);
    }
    
    public List<String> getAvailableStrategies() {
        return strategies.stream()
                .map(BaseRecommendationStrategy::getStrategyType)
                .toList();
    }
}
