package com.timebank.service.recommendation;

import com.timebank.entity.Recommendation;
import com.timebank.entity.SkillFusionTask;
import com.timebank.entity.UserProfile;
import com.timebank.repository.SkillFusionTaskRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class SkillFusionRecommendationStrategy extends AbstractRecommendationStrategy<SkillFusionTask> {
    
    @Autowired
    private SkillFusionTaskRepository skillFusionTaskRepository;
    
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
    public double getScoreThreshold() {
        try {
            return weightsConfig.getSkillFusion().getScoreThreshold();
        } catch (Exception e) {
            log.warn("Could not get skill fusion score threshold, using default: {}", e.getMessage());
            return 0.5;
        }
    }
    
    @Override
    public List<SkillFusionTask> fetchCandidates(Long userId, UserProfile profile) {
        try {
            return skillFusionTaskRepository.findByStatusOrderByCreatedAtDesc("recruiting");
        } catch (Exception e) {
            log.error("Error fetching skill fusion candidates: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    protected Long getProviderId(SkillFusionTask task) {
        try {
            return task.getPublisher() != null ? task.getPublisher().getId() : null;
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    protected Long extractTargetId(SkillFusionTask task) {
        return task.getId();
    }
    
    @Override
    protected String getCandidateTitle(SkillFusionTask task) {
        return task.getTitle();
    }
    
    @Override
    protected String getCandidateDescription(SkillFusionTask task) {
        return task.getDescription();
    }
    
    @Override
    protected String getCandidateCategory(SkillFusionTask task) {
        return null;
    }
    
    @Override
    protected Double getCandidatePrice(SkillFusionTask task) {
        return task.getTotalReward();
    }
    
    @Override
    protected String getCandidateLocation(SkillFusionTask task) {
        return task.getLocation();
    }
    
    @Override
    protected String getCandidateImageUrl(SkillFusionTask task) {
        return null;
    }
    
    @Override
    public double calculateScore(SkillFusionTask task, UserProfile profile) {
        try {
            double score = 0.0;
            RecommendationWeightsConfig.SkillFusionWeights weights = weightsConfig.getSkillFusion();
            
            if (!isNullOrEmpty(profile.getSkillsJson()) && !profile.getSkillsJson().equals("[]")) {
                score += weights.getSkillsWeight();
            }
            
            if (task.canJoin()) {
                score += weights.getRecruitingWeight();
            }
            
            double totalReward = task.getTotalReward() != null ? task.getTotalReward() : 0.0;
            if (totalReward > weights.getRewardThreshold()) {
                score += weights.getRewardWeight();
            }
            
            if (isLocationMatch(profile.getLocationPreference(), task.getLocation())) {
                score += weights.getLocationWeight();
            }
            
            score = addRandomFactor(score);
            
            return Math.min(1.0, Math.max(0.0, score));
            
        } catch (Exception e) {
            log.error("Error calculating skill fusion score: {}", e.getMessage(), e);
            return 0.0;
        }
    }
    
    @Override
    public String buildReasons(SkillFusionTask task, UserProfile profile) {
        List<String> reasons = new ArrayList<>();
        RecommendationWeightsConfig.SkillFusionWeights weights = weightsConfig.getSkillFusion();
        
        try {
            if (task.canJoin()) {
                reasons.add("任务正在招募成员");
            }
            
            double totalReward = task.getTotalReward() != null ? task.getTotalReward() : 0.0;
            if (totalReward > weights.getRewardThreshold()) {
                reasons.add("奖励丰厚");
            }
            
            if (!isNullOrEmpty(profile.getSkillsJson()) && !profile.getSkillsJson().equals("[]")) {
                reasons.add("您的技能可能适合这个任务");
            }
            
        } catch (Exception e) {
            log.warn("Error building skill fusion reasons: {}", e.getMessage());
        }
        
        return joinReasons(reasons);
    }
}
