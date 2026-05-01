package com.timebank.service.recommendation;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "recommendation.weights")
public class RecommendationWeightsConfig {
    
    private ServiceWeights service = new ServiceWeights();
    private BeneficiaryWeights beneficiary = new BeneficiaryWeights();
    private SkillFusionWeights skillFusion = new SkillFusionWeights();
    private FutureTaskWeights futureTask = new FutureTaskWeights();
    
    private int defaultRecommendationCount = 10;
    private double baseScoreThreshold = 0.3;
    private double randomFactorMin = 0.5;
    private double randomFactorMax = 1.0;
    private double randomWeight = 0.2;
    
    @Data
    public static class ServiceWeights {
        private double preferredCategoryWeight = 0.3;
        private double popularityWeight = 0.1;
        private int popularityThreshold = 10;
        private double priceRangeWeight = 0.2;
        private double locationWeight = 0.2;
        private double scoreThreshold = 0.3;
    }
    
    @Data
    public static class BeneficiaryWeights {
        private double featuredWeight = 0.2;
        private double priorityWeight = 0.1;
        private double donationHistoryWeight = 0.2;
        private double interestsWeight = 0.1;
        private double scoreThreshold = 0.4;
    }
    
    @Data
    public static class SkillFusionWeights {
        private double skillsWeight = 0.3;
        private double recruitingWeight = 0.2;
        private double rewardWeight = 0.2;
        private double rewardThreshold = 10.0;
        private double locationWeight = 0.1;
        private double scoreThreshold = 0.5;
    }
    
    @Data
    public static class FutureTaskWeights {
        private double interestCategoryWeight = 0.3;
        private double rewardWeight = 0.2;
        private double rewardThreshold = 5.0;
        private double urgencyWeight = 0.1;
        private int urgencyDays = 30;
        private double scoreThreshold = 0.4;
    }
    
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("defaultRecommendationCount", defaultRecommendationCount);
        map.put("baseScoreThreshold", baseScoreThreshold);
        map.put("randomFactorMin", randomFactorMin);
        map.put("randomFactorMax", randomFactorMax);
        map.put("randomWeight", randomWeight);
        map.put("service", service);
        map.put("beneficiary", beneficiary);
        map.put("skillFusion", skillFusion);
        map.put("futureTask", futureTask);
        return map;
    }
}
