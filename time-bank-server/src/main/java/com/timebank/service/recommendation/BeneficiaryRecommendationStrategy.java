package com.timebank.service.recommendation;

import com.timebank.entity.Beneficiary;
import com.timebank.entity.Recommendation;
import com.timebank.entity.UserProfile;
import com.timebank.repository.BeneficiaryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class BeneficiaryRecommendationStrategy extends AbstractRecommendationStrategy<Beneficiary> {
    
    @Autowired
    private BeneficiaryRepository beneficiaryRepository;
    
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
    public double getScoreThreshold() {
        try {
            return weightsConfig.getBeneficiary().getScoreThreshold();
        } catch (Exception e) {
            log.warn("Could not get beneficiary score threshold, using default: {}", e.getMessage());
            return 0.4;
        }
    }
    
    @Override
    public List<Beneficiary> fetchCandidates(Long userId, UserProfile profile) {
        try {
            return beneficiaryRepository.findByActiveTrueOrderByPriorityDesc();
        } catch (Exception e) {
            log.error("Error fetching beneficiary candidates: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    protected Long getProviderId(Beneficiary beneficiary) {
        return null;
    }
    
    @Override
    public boolean shouldFilter(Long userId, Beneficiary candidate) {
        return false;
    }
    
    @Override
    protected Long extractTargetId(Beneficiary beneficiary) {
        return beneficiary.getId();
    }
    
    @Override
    protected String getCandidateTitle(Beneficiary beneficiary) {
        return beneficiary.getName();
    }
    
    @Override
    protected String getCandidateDescription(Beneficiary beneficiary) {
        return beneficiary.getDescription();
    }
    
    @Override
    protected String getCandidateCategory(Beneficiary beneficiary) {
        return beneficiary.getType();
    }
    
    @Override
    protected Double getCandidatePrice(Beneficiary beneficiary) {
        return null;
    }
    
    @Override
    protected String getCandidateLocation(Beneficiary beneficiary) {
        return beneficiary.getAddress();
    }
    
    @Override
    protected String getCandidateImageUrl(Beneficiary beneficiary) {
        return beneficiary.getImageUrl();
    }
    
    @Override
    public double calculateScore(Beneficiary beneficiary, UserProfile profile) {
        try {
            double score = 0.0;
            RecommendationWeightsConfig.BeneficiaryWeights weights = weightsConfig.getBeneficiary();
            
            if (Boolean.TRUE.equals(beneficiary.getFeatured())) {
                score += weights.getFeaturedWeight();
            }
            
            int priority = beneficiary.getPriority() != null ? beneficiary.getPriority() : 0;
            score += weights.getPriorityWeight() * Math.min(priority, 10);
            
            double totalDonations = profile.getTotalDonations() != null ? profile.getTotalDonations() : 0.0;
            if (totalDonations > 0) {
                score += weights.getDonationHistoryWeight();
            }
            
            if (!isNullOrEmpty(beneficiary.getNeedsDescription()) &&
                !isNullOrEmpty(profile.getInterestsJson()) &&
                !profile.getInterestsJson().equals("[]")) {
                score += weights.getInterestsWeight();
            }
            
            score = addRandomFactor(score);
            
            return Math.min(1.0, Math.max(0.0, score));
            
        } catch (Exception e) {
            log.error("Error calculating beneficiary score: {}", e.getMessage(), e);
            return 0.0;
        }
    }
    
    @Override
    public String buildReasons(Beneficiary beneficiary, UserProfile profile) {
        List<String> reasons = new ArrayList<>();
        RecommendationWeightsConfig.BeneficiaryWeights weights = weightsConfig.getBeneficiary();
        
        try {
            if (Boolean.TRUE.equals(beneficiary.getFeatured())) {
                reasons.add("这是推荐的重点帮助对象");
            }
            
            int priority = beneficiary.getPriority() != null ? beneficiary.getPriority() : 0;
            if (priority > 0) {
                reasons.add("需求优先级较高");
            }
            
            double totalDonations = profile.getTotalDonations() != null ? profile.getTotalDonations() : 0.0;
            if (totalDonations > 0) {
                reasons.add("感谢您的爱心，我们为您精选了需要帮助的群体");
            }
            
        } catch (Exception e) {
            log.warn("Error building beneficiary reasons: {}", e.getMessage());
        }
        
        return joinReasons(reasons);
    }
}
