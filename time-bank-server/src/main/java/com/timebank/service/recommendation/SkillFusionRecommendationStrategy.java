package com.timebank.service.recommendation;

import com.timebank.common.BusinessConstants;
import com.timebank.entity.Recommendation;
import com.timebank.entity.SkillFusionTask;
import com.timebank.entity.UserProfile;
import com.timebank.repository.SkillFusionTaskRepository;
import com.timebank.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class SkillFusionRecommendationStrategy extends BaseRecommendationStrategy<SkillFusionTask> {
    
    private final SkillFusionTaskRepository skillFusionTaskRepository;
    
    public SkillFusionRecommendationStrategy(
            UserRepository userRepository,
            RecommendationWeightsConfig weightsConfig,
            SkillFusionTaskRepository skillFusionTaskRepository) {
        super(userRepository, weightsConfig);
        this.skillFusionTaskRepository = skillFusionTaskRepository;
    }
    
    @Override
    public String getStrategyType() {
        return "SKILL_FUSION";
    }
    
    @Override
    public Recommendation.RecommendationType getRecommendationType() {
        return Recommendation.RecommendationType.COLLABORATIVE;
    }
    
    @Override
    public Recommendation.TargetType getTargetType() {
        return Recommendation.TargetType.SKILL_FUSION;
    }
    
    @Override
    protected List<SkillFusionTask> fetchCandidates(Long userId, UserProfile profile) {
        return skillFusionTaskRepository.findByStatusOrderByCreatedAtDesc(BusinessConstants.TaskStatus.RECRUITING);
    }
    
    @Override
    protected Long getProviderId(SkillFusionTask task) {
        return Optional.ofNullable(task.getPublisher())
                .map(SkillFusionTask::getPublisher)
                .orElse(null);
    }
    
    @Override
    protected Long extractTargetId(SkillFusionTask task) {
        return task.getId();
    }
    
    @Override
    protected String extractTitle(SkillFusionTask task) {
        return task.getTitle();
    }
    
    @Override
    protected String extractDescription(SkillFusionTask task) {
        return task.getDescription();
    }
    
    @Override
    protected Double extractPrice(SkillFusionTask task) {
        return task.getTotalReward();
    }
    
    @Override
    protected String extractLocation(SkillFusionTask task) {
        return task.getLocation();
    }
    
    @Override
    protected double getScoreThreshold() {
        return weightsConfig.getSkillFusion().getScoreThreshold();
    }
    
    @Override
    protected double calculateScore(SkillFusionTask task, UserProfile profile) {
        double score = 0.0;
        RecommendationWeightsConfig.SkillFusionWeights weights = weightsConfig.getSkillFusion();
        
        if (!isNullOrEmpty(profile.getSkillsJson()) && !profile.getSkillsJson().equals("[]")) {
            score += weights.getSkillsWeight();
        }
        
        if (task.canJoin()) {
            score += weights.getRecruitingWeight();
        }
        
        double totalReward = safeOrDefault(task.getTotalReward(), 0.0);
        if (totalReward > weights.getRewardThreshold()) {
            score += weights.getRewardWeight();
        }
        
        if (safeContains(task.getLocation(), profile.getLocationPreference())) {
            score += weights.getLocationWeight();
        }
        
        return addRandomFactor(score);
    }
    
    @Override
    protected List<String> buildReasons(SkillFusionTask task, UserProfile profile) {
        List<String> reasons = new ArrayList<>();
        RecommendationWeightsConfig.SkillFusionWeights weights = weightsConfig.getSkillFusion();
        
        if (task.canJoin()) {
            reasons.add("任务正在招募成员");
        }
        
        double totalReward = safeOrDefault(task.getTotalReward(), 0.0);
        if (totalReward > weights.getRewardThreshold()) {
            reasons.add("奖励丰厚");
        }
        
        if (!isNullOrEmpty(profile.getSkillsJson()) && !profile.getSkillsJson().equals("[]")) {
            reasons.add("您的技能可能适合这个任务");
        }
        
        return reasons;
    }
}
