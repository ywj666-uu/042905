package com.timebank.service.recommendation;

import com.timebank.common.BusinessConstants;
import com.timebank.entity.FutureTask;
import com.timebank.entity.Recommendation;
import com.timebank.entity.UserProfile;
import com.timebank.repository.FutureTaskRepository;
import com.timebank.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;

@Component
public class FutureTaskRecommendationStrategy extends BaseRecommendationStrategy<FutureTask> {
    
    private final FutureTaskRepository futureTaskRepository;
    
    public FutureTaskRecommendationStrategy(
            UserRepository userRepository,
            RecommendationWeightsConfig weightsConfig,
            FutureTaskRepository futureTaskRepository) {
        super(userRepository, weightsConfig);
        this.futureTaskRepository = futureTaskRepository;
    }
    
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
    protected List<FutureTask> fetchCandidates(Long userId, UserProfile profile) {
        return futureTaskRepository.findByStatusOrderByTargetDateAsc(BusinessConstants.TaskStatus.OPEN);
    }
    
    @Override
    protected Long getProviderId(FutureTask task) {
        return Optional.ofNullable(task.getPublisher())
                .map(FutureTask::getPublisher)
                .orElse(null);
    }
    
    @Override
    protected Long extractTargetId(FutureTask task) {
        return task.getId();
    }
    
    @Override
    protected String extractTitle(FutureTask task) {
        return task.getTitle();
    }
    
    @Override
    protected String extractDescription(FutureTask task) {
        return task.getDescription();
    }
    
    @Override
    protected String extractCategory(FutureTask task) {
        return task.getCategory();
    }
    
    @Override
    protected Double extractPrice(FutureTask task) {
        return task.getEstimatedTimeReward() != null ? task.getEstimatedTimeReward() : task.getTotalReward();
    }
    
    @Override
    protected String extractLocation(FutureTask task) {
        return task.getLocation();
    }
    
    @Override
    protected double getScoreThreshold() {
        return weightsConfig.getFutureTask().getScoreThreshold();
    }
    
    @Override
    protected double calculateScore(FutureTask task, UserProfile profile) {
        double score = 0.0;
        RecommendationWeightsConfig.FutureTaskWeights weights = weightsConfig.getFutureTask();
        
        if (safeContains(profile.getInterestsJson(), task.getCategory())) {
            score += weights.getInterestCategoryWeight();
        }
        
        double reward = task.getEstimatedTimeReward() != null ? task.getEstimatedTimeReward() : safeOrDefault(task.getTotalReward(), 0.0);
        if (reward > weights.getRewardThreshold()) {
            score += weights.getRewardWeight();
        }
        
        if (task.getTargetDate() != null && task.getTargetDate().isBefore(LocalDateTime.now().plusDays(weights.getUrgencyDays()))) {
            score += weights.getUrgencyWeight();
        }
        
        return addRandomFactor(score);
    }
    
    @Override
    protected List<String> buildReasons(FutureTask task, UserProfile profile) {
        List<String> reasons = new ArrayList<>();
        RecommendationWeightsConfig.FutureTaskWeights weights = weightsConfig.getFutureTask();
        
        double reward = task.getEstimatedTimeReward() != null ? task.getEstimatedTimeReward() : safeOrDefault(task.getTotalReward(), 0.0);
        if (reward > weights.getRewardThreshold()) {
            reasons.add("预估奖励丰富");
        }
        
        if (task.getTargetDate() != null) {
            reasons.add("任务日期: " + task.getTargetDate().toLocalDate());
        }
        
        return reasons;
    }
}
