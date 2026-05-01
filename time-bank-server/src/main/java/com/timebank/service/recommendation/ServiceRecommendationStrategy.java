package com.timebank.service.recommendation;

import com.timebank.common.BusinessConstants;
import com.timebank.entity.Recommendation;
import com.timebank.entity.Service;
import com.timebank.entity.UserProfile;
import com.timebank.repository.ServiceRepository;
import com.timebank.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ServiceRecommendationStrategy extends BaseRecommendationStrategy<Service> {
    
    private final ServiceRepository serviceRepository;
    
    public ServiceRecommendationStrategy(
            UserRepository userRepository,
            RecommendationWeightsConfig weightsConfig,
            ServiceRepository serviceRepository) {
        super(userRepository, weightsConfig);
        this.serviceRepository = serviceRepository;
    }
    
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
    protected List<Service> fetchCandidates(Long userId, UserProfile profile) {
        return serviceRepository.findByStatusOrderByViewCountDesc(BusinessConstants.ServiceStatus.AVAILABLE);
    }
    
    @Override
    protected Long getProviderId(Service service) {
        return Optional.ofNullable(service.getProvider())
                .map(Service::getProvider)
                .orElse(null);
    }
    
    @Override
    protected Long extractTargetId(Service service) {
        return service.getId();
    }
    
    @Override
    protected String extractTitle(Service service) {
        return service.getTitle();
    }
    
    @Override
    protected String extractDescription(Service service) {
        return service.getDescription();
    }
    
    @Override
    protected String extractCategory(Service service) {
        return service.getCategory();
    }
    
    @Override
    protected Double extractPrice(Service service) {
        return service.getTimePrice();
    }
    
    @Override
    protected String extractLocation(Service service) {
        return service.getLocation();
    }
    
    @Override
    protected double getScoreThreshold() {
        return weightsConfig.getService().getScoreThreshold();
    }
    
    @Override
    protected double calculateScore(Service service, UserProfile profile) {
        double score = 0.0;
        RecommendationWeightsConfig.ServiceWeights weights = weightsConfig.getService();
        
        if (safeContains(profile.getPreferredCategoriesJson(), service.getCategory())) {
            score += weights.getPreferredCategoryWeight();
        }
        
        int viewCount = safeOrDefault(service.getViewCount(), 0);
        if (viewCount > weights.getPopularityThreshold()) {
            score += weights.getPopularityWeight();
        }
        
        Double price = service.getTimePrice();
        double minPrice = safeOrDefault(profile.getPriceRangeMin(), 0.0);
        double maxPrice = safeOrDefault(profile.getPriceRangeMax(), Double.MAX_VALUE);
        if (price != null && price >= minPrice && price <= maxPrice) {
            score += weights.getPriceRangeWeight();
        }
        
        if (safeContains(service.getLocation(), profile.getLocationPreference())) {
            score += weights.getLocationWeight();
        }
        
        return addRandomFactor(score);
    }
    
    @Override
    protected List<String> buildReasons(Service service, UserProfile profile) {
        List<String> reasons = new ArrayList<>();
        RecommendationWeightsConfig.ServiceWeights weights = weightsConfig.getService();
        
        if (safeContains(profile.getPreferredCategoriesJson(), service.getCategory())) {
            reasons.add("符合您的兴趣类别偏好");
        }
        
        int viewCount = safeOrDefault(service.getViewCount(), 0);
        if (viewCount > weights.getPopularityThreshold()) {
            reasons.add("这是一个热门服务");
        }
        
        Double price = service.getTimePrice();
        double minPrice = safeOrDefault(profile.getPriceRangeMin(), 0.0);
        double maxPrice = safeOrDefault(profile.getPriceRangeMax(), Double.MAX_VALUE);
        if (price != null && price >= minPrice && price <= maxPrice) {
            reasons.add("价格在您的预算范围内");
        }
        
        return reasons;
    }
}
