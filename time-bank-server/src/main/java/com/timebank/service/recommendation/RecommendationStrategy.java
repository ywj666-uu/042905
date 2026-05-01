package com.timebank.service.recommendation;

import com.timebank.entity.Recommendation;
import com.timebank.entity.UserProfile;

import java.util.List;

public interface RecommendationStrategy<T> {
    
    String getStrategyType();
    
    Recommendation.RecommendationType getRecommendationType();
    
    Recommendation.TargetType getTargetType();
    
    List<T> fetchCandidates(Long userId, UserProfile profile);
    
    boolean shouldFilter(Long userId, T candidate);
    
    double calculateScore(T candidate, UserProfile profile);
    
    double getScoreThreshold();
    
    String buildReasons(T candidate, UserProfile profile);
    
    Recommendation buildRecommendation(Long userId, T candidate, double score, String reasons);
    
    default int getMaxRecommendations() {
        return 10;
    }
}
