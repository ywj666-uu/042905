package com.timebank.service.recommendation;

import com.timebank.entity.Recommendation;
import com.timebank.entity.UserProfile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class RecommendationGenerator {
    
    private final List<RecommendationStrategy<?>> strategies;
    private final RecommendationWeightsConfig weightsConfig;
    
    public <T> List<Recommendation> generateForStrategy(
            RecommendationStrategy<T> strategy,
            Long userId,
            UserProfile profile
    ) {
        List<Recommendation> recommendations = new ArrayList<>();
        
        try {
            log.info("Generating recommendations using strategy: {}", strategy.getStrategyType());
            
            List<T> candidates = strategy.fetchCandidates(userId, profile);
            log.debug("Fetched {} candidates for strategy: {}", candidates.size(), strategy.getStrategyType());
            
            for (T candidate : candidates) {
                try {
                    if (strategy.shouldFilter(userId, candidate)) {
                        log.trace("Filtered out candidate for user {}", userId);
                        continue;
                    }
                    
                    double score = strategy.calculateScore(candidate, profile);
                    
                    if (score >= strategy.getScoreThreshold()) {
                        String reasons = strategy.buildReasons(candidate, profile);
                        Recommendation rec = strategy.buildRecommendation(userId, candidate, score, reasons);
                        
                        if (rec != null) {
                            recommendations.add(rec);
                        }
                    }
                    
                } catch (Exception e) {
                    log.warn("Error processing candidate in strategy {}: {}", 
                            strategy.getStrategyType(), e.getMessage());
                }
            }
            
            recommendations.sort(Comparator.comparingDouble(Recommendation::getScore).reversed());
            
            int maxCount = Math.min(recommendations.size(), strategy.getMaxRecommendations());
            recommendations = recommendations.subList(0, maxCount);
            
            log.info("Generated {} recommendations using strategy: {}", 
                    recommendations.size(), strategy.getStrategyType());
            
        } catch (Exception e) {
            log.error("Error generating recommendations with strategy {}: {}", 
                    strategy.getStrategyType(), e.getMessage(), e);
        }
        
        return recommendations;
    }
    
    public List<Recommendation> generateAllStrategies(Long userId, UserProfile profile) {
        List<Recommendation> allRecommendations = new ArrayList<>();
        
        for (RecommendationStrategy<?> strategy : strategies) {
            try {
                List<Recommendation> strategyRecs = generateForStrategy(strategy, userId, profile);
                allRecommendations.addAll(strategyRecs);
            } catch (Exception e) {
                log.error("Error with strategy {}: {}", strategy.getStrategyType(), e.getMessage());
            }
        }
        
        allRecommendations.sort(Comparator.comparingDouble(Recommendation::getScore).reversed());
        
        int maxCount = Math.min(allRecommendations.size(), weightsConfig.getDefaultRecommendationCount() * 2);
        return allRecommendations.subList(0, maxCount);
    }
    
    @SuppressWarnings("unchecked")
    public <T> List<Recommendation> generateByType(Long userId, UserProfile profile, String strategyType) {
        Optional<RecommendationStrategy<?>> strategyOpt = strategies.stream()
                .filter(s -> s.getStrategyType().equals(strategyType))
                .findFirst();
        
        if (strategyOpt.isEmpty()) {
            log.warn("No strategy found for type: {}", strategyType);
            return new ArrayList<>();
        }
        
        return generateForStrategy((RecommendationStrategy<T>) strategyOpt.get(), userId, profile);
    }
    
    public List<String> getAvailableStrategies() {
        return strategies.stream()
                .map(RecommendationStrategy::getStrategyType)
                .toList();
    }
}
