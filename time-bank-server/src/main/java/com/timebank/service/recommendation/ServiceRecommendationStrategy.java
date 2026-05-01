package com.timebank.service.recommendation;

import com.timebank.entity.Recommendation;
import com.timebank.entity.Service;
import com.timebank.entity.UserProfile;
import com.timebank.repository.ServiceRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class ServiceRecommendationStrategy extends AbstractRecommendationStrategy<Service> {
    
    @Autowired
    private ServiceRepository serviceRepository;
    
    @Override
    public String getStrategyType() {
        return "SERVICE";
    }
    
    @Override
    public Recommendation.RecommendationType getRecommendationType() {
        return Recommendation.RecommendationType.SERVICE;
    }
    
    @Override
    public Recommendation.TargetType getTargetType() {
        return Recommendation.TargetType.SERVICE;
    }
    
    @Override
    public double getScoreThreshold() {
        try {
            return weightsConfig.getService().getScoreThreshold();
        } catch (Exception e) {
            log.warn("Could not get service score threshold, using default: {}", e.getMessage());
            return 0.3;
        }
    }
    
    @Override
    public List<Service> fetchCandidates(Long userId, UserProfile profile) {
        try {
            return serviceRepository.findByStatusOrderByViewCountDesc("available");
        } catch (Exception e) {
            log.error("Error fetching service candidates: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    protected Long getProviderId(Service service) {
        try {
            return service.getProvider() != null ? service.getProvider().getId() : null;
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    protected Long extractTargetId(Service service) {
        return service.getId();
    }
    
    @Override
    protected String getCandidateTitle(Service service) {
        return service.getTitle();
    }
    
    @Override
    protected String getCandidateDescription(Service service) {
        return service.getDescription();
    }
    
    @Override
    protected String getCandidateCategory(Service service) {
        return service.getCategory();
    }
    
    @Override
    protected Double getCandidatePrice(Service service) {
        return service.getTimePrice();
    }
    
    @Override
    protected String getCandidateLocation(Service service) {
        return service.getLocation();
    }
    
    @Override
    protected String getCandidateImageUrl(Service service) {
        return null;
    }
    
    @Override
    public double calculateScore(Service service, UserProfile profile) {
        try {
            double score = 0.0;
            RecommendationWeightsConfig.ServiceWeights weights = weightsConfig.getService();
            
            if (containsCategory(profile.getPreferredCategoriesJson(), service.getCategory())) {
                score += weights.getPreferredCategoryWeight();
                log.debug("Service score +{} for category match: {}", weights.getPreferredCategoryWeight(), service.getCategory());
            }
            
            if (service.getViewCount() != null && service.getViewCount() > weights.getPopularityThreshold()) {
                score += weights.getPopularityWeight();
            }
            
            if (isInPriceRange(service, profile)) {
                score += weights.getPriceRangeWeight();
            }
            
            if (isLocationMatch(profile.getLocationPreference(), service.getLocation())) {
                score += weights.getLocationWeight();
            }
            
            score = addRandomFactor(score);
            
            return Math.min(1.0, Math.max(0.0, score));
            
        } catch (Exception e) {
            log.error("Error calculating service score: {}", e.getMessage(), e);
            return 0.0;
        }
    }
    
    private boolean isInPriceRange(Service service, UserProfile profile) {
        if (service.getTimePrice() == null) return false;
        double minPrice = profile.getPriceRangeMin() != null ? profile.getPriceRangeMin() : 0.0;
        double maxPrice = profile.getPriceRangeMax() != null ? profile.getPriceRangeMax() : Double.MAX_VALUE;
        return service.getTimePrice() >= minPrice && service.getTimePrice() <= maxPrice;
    }
    
    @Override
    public String buildReasons(Service service, UserProfile profile) {
        List<String> reasons = new ArrayList<>();
        RecommendationWeightsConfig.ServiceWeights weights = weightsConfig.getService();
        
        try {
            if (containsCategory(profile.getPreferredCategoriesJson(), service.getCategory())) {
                reasons.add("符合您的兴趣类别偏好");
            }
            
            if (service.getViewCount() != null && service.getViewCount() > weights.getPopularityThreshold()) {
                reasons.add("这是一个热门服务");
            }
            
            if (isInPriceRange(service, profile)) {
                reasons.add("价格在您的预算范围内");
            }
            
        } catch (Exception e) {
            log.warn("Error building service reasons: {}", e.getMessage());
        }
        
        return joinReasons(reasons);
    }
}
