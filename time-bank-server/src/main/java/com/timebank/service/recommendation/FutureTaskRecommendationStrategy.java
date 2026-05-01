package com.timebank.service.recommendation;

import com.timebank.entity.FutureTask;
import com.timebank.entity.Recommendation;
import com.timebank.entity.UserProfile;
import com.timebank.repository.FutureTaskRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class FutureTaskRecommendationStrategy extends AbstractRecommendationStrategy<FutureTask> {
    
    @Autowired
    private FutureTaskRepository futureTaskRepository;
    
    @Override
    public String getStrategyType() {
        return "FUTURE_TASK";
    }
    
    @Override
    public Recommendation.RecommendationType getRecommendationType() {
        return Recommendation.RecommendationType.AI_PREDICTED;
    }
    
    @Override
    public Recommendation.TargetType getTargetType() {
        return Recommendation.TargetType.FUTURE_TASK;
    }
    
    @Override
    public double getScoreThreshold() {
        try {
            return weightsConfig.getFutureTask().getScoreThreshold();
        } catch (Exception e) {
            log.warn("Could not get future task score threshold, using default: {}", e.getMessage());
            return 0.4;
        }
    }
    
    @Override
    public List<FutureTask> fetchCandidates(Long userId, UserProfile profile) {
        try {
            return futureTaskRepository.findByStatusOrderByTargetDateAsc("open");
        } catch (Exception e) {
            log.error("Error fetching future task candidates: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    protected Long getProviderId(FutureTask task) {
        try {
            return task.getPublisher() != null ? task.getPublisher().getId() : null;
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    protected Long extractTargetId(FutureTask task) {
        return task.getId();
    }
    
    @Override
    protected String getCandidateTitle(FutureTask task) {
        return task.getTitle();
    }
    
    @Override
    protected String getCandidateDescription(FutureTask task) {
        return task.getDescription();
    }
    
    @Override
    protected String getCandidateCategory(FutureTask task) {
        return task.getCategory();
    }
    
    @Override
    protected Double getCandidatePrice(FutureTask task) {
        return task.getEstimatedTimeReward() != null ? task.getEstimatedTimeReward() : task.getTotalReward();
    }
    
    @Override
    protected String getCandidateLocation(FutureTask task) {
        return task.getLocation();
    }
    
    @Override
    protected String getCandidateImageUrl(FutureTask task) {
        return null;
    }
    
    @Override
    public double calculateScore(FutureTask task, UserProfile profile) {
        try {
            double score = 0.0;
            RecommendationWeightsConfig.FutureTaskWeights weights = weightsConfig.getFutureTask();
            
            if (containsCategory(profile.getInterestsJson(), task.getCategory())) {
                score += weights.getInterestCategoryWeight();
            }
            
            double reward = task.getEstimatedTimeReward() != null ? task.getEstimatedTimeReward() : task.getTotalReward();
            if (reward > weights.getRewardThreshold()) {
                score += weights.getRewardWeight();
            }
            
            if (task.getTargetDate() != null &&
                task.getTargetDate().isBefore(LocalDateTime.now().plusDays(weights.getUrgencyDays()))) {
                score += weights.getUrgencyWeight();
            }
            
            score = addRandomFactor(score);
            
            return Math.min(1.0, Math.max(0.0, score));
            
        } catch (Exception e) {
            log.error("Error calculating future task score: {}", e.getMessage(), e);
            return 0.0;
        }
    }
    
    @Override
    public String buildReasons(FutureTask task, UserProfile profile) {
        List<String> reasons = new ArrayList<>();
        RecommendationWeightsConfig.FutureTaskWeights weights = weightsConfig.getFutureTask();
        
        try {
            double reward = task.getEstimatedTimeReward() != null ? task.getEstimatedTimeReward() : task.getTotalReward();
            if (reward > weights.getRewardThreshold()) {
                reasons.add("预估奖励丰富");
            }
            
            if (task.getTargetDate() != null) {
                reasons.add("任务日期: " + task.getTargetDate().toLocalDate());
            }
            
        } catch (Exception e) {
            log.warn("Error building future task reasons: {}", e.getMessage());
        }
        
        return joinReasons(reasons);
    }
}
