package com.timebank.service.recommendation;

import com.timebank.entity.Beneficiary;
import com.timebank.entity.Recommendation;
import com.timebank.entity.UserProfile;
import com.timebank.repository.BeneficiaryRepository;
import com.timebank.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class BeneficiaryRecommendationStrategy extends BaseRecommendationStrategy<Beneficiary> {
    
    private final BeneficiaryRepository beneficiaryRepository;
    
    public BeneficiaryRecommendationStrategy(
            UserRepository userRepository,
            RecommendationWeightsConfig weightsConfig,
            BeneficiaryRepository beneficiaryRepository) {
        super(userRepository, weightsConfig);
        this.beneficiaryRepository = beneficiaryRepository;
    }
    
    @Override
    public String getStrategyType() {
        return "BENEFICIARY";
    }
    
    @Override
    public Recommendation.RecommendationType getRecommendationType() {
        return Recommendation.RecommendationType.DONATION;
    }
    
    @Override
    public Recommendation.TargetType getTargetType() {
        return Recommendation.TargetType.BENEFICIARY;
    }
    
    @Override
    protected List<Beneficiary> fetchCandidates(Long userId, UserProfile profile) {
        return beneficiaryRepository.findByActiveTrueOrderByPriorityDesc();
    }
    
    @Override
    protected Long extractTargetId(Beneficiary beneficiary) {
        return beneficiary.getId();
    }
    
    @Override
    protected String extractTitle(Beneficiary beneficiary) {
        return beneficiary.getName();
    }
    
    @Override
    protected String extractDescription(Beneficiary beneficiary) {
        return beneficiary.getDescription();
    }
    
    @Override
    protected String extractCategory(Beneficiary beneficiary) {
        return beneficiary.getType();
    }
    
    @Override
    protected String extractLocation(Beneficiary beneficiary) {
        return beneficiary.getAddress();
    }
    
    @Override
    protected String extractImageUrl(Beneficiary beneficiary) {
        return beneficiary.getImageUrl();
    }
    
    @Override
    protected double getScoreThreshold() {
        return weightsConfig.getBeneficiary().getScoreThreshold();
    }
    
    @Override
    protected double calculateScore(Beneficiary beneficiary, UserProfile profile) {
        double score = 0.0;
        RecommendationWeightsConfig.BeneficiaryWeights weights = weightsConfig.getBeneficiary();
        
        if (Boolean.TRUE.equals(beneficiary.getFeatured())) {
            score += weights.getFeaturedWeight();
        }
        
        int priority = safeOrDefault(beneficiary.getPriority(), 0);
        score += weights.getPriorityWeight() * Math.min(priority, 10);
        
        double totalDonations = safeOrDefault(profile.getTotalDonations(), 0.0);
        if (totalDonations > 0) {
            score += weights.getDonationHistoryWeight();
        }
        
        if (!isNullOrEmpty(beneficiary.getNeedsDescription()) && !isNullOrEmpty(profile.getInterestsJson())) {
            score += weights.getInterestsWeight();
        }
        
        return addRandomFactor(score);
    }
    
    @Override
    protected List<String> buildReasons(Beneficiary beneficiary, UserProfile profile) {
        List<String> reasons = new ArrayList<>();
        RecommendationWeightsConfig.BeneficiaryWeights weights = weightsConfig.getBeneficiary();
        
        if (Boolean.TRUE.equals(beneficiary.getFeatured())) {
            reasons.add("这是推荐的重点帮助对象");
        }
        
        int priority = safeOrDefault(beneficiary.getPriority(), 0);
        if (priority > 0) {
            reasons.add("需求优先级较高");
        }
        
        double totalDonations = safeOrDefault(profile.getTotalDonations(), 0.0);
        if (totalDonations > 0) {
            reasons.add("感谢您的爱心，我们为您精选了需要帮助的群体");
        }
        
        return reasons;
    }
}
