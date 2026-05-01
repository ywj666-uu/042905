package com.timebank.service;

import com.timebank.entity.User;
import com.timebank.entity.UserProfile;
import com.timebank.repository.UserProfileRepository;
import com.timebank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserProfileService {
    
    private final UserProfileRepository userProfileRepository;
    private final UserRepository userRepository;
    
    @Transactional(readOnly = true)
    public Optional<UserProfile> getByUserId(Long userId) {
        return userProfileRepository.findByUserId(userId);
    }
    
    @Transactional(readOnly = true)
    public UserProfile getOrCreateByUserId(Long userId) {
        return userProfileRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultProfile(userId));
    }
    
    @Transactional
    public UserProfile createDefaultProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        
        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setSkillsJson("[]");
        profile.setInterestsJson("[]");
        profile.setBehaviorTagsJson("[]");
        profile.setPreferredCategoriesJson("[]");
        profile.setDonationPatternJson("{}");
        profile.setServicePatternJson("{}");
        profile.setActiveHoursJson("{}");
        profile.setPersonaType(analyzePersonaType(profile));
        profile.setPersonaConfidence(0.5);
        
        return userProfileRepository.save(profile);
    }
    
    @Transactional
    public UserProfile updateProfile(Long userId, UserProfile updateProfile) {
        UserProfile profile = getOrCreateByUserId(userId);
        
        if (updateProfile.getSkillsJson() != null) {
            profile.setSkillsJson(updateProfile.getSkillsJson());
        }
        if (updateProfile.getInterestsJson() != null) {
            profile.setInterestsJson(updateProfile.getInterestsJson());
        }
        if (updateProfile.getBehaviorTagsJson() != null) {
            profile.setBehaviorTagsJson(updateProfile.getBehaviorTagsJson());
        }
        if (updateProfile.getPreferredCategoriesJson() != null) {
            profile.setPreferredCategoriesJson(updateProfile.getPreferredCategoriesJson());
        }
        if (updateProfile.getLocationPreference() != null) {
            profile.setLocationPreference(updateProfile.getLocationPreference());
        }
        if (updateProfile.getPriceRangeMin() != null) {
            profile.setPriceRangeMin(updateProfile.getPriceRangeMin());
        }
        if (updateProfile.getPriceRangeMax() != null) {
            profile.setPriceRangeMax(updateProfile.getPriceRangeMax());
        }
        
        profile.setLastUpdatedAt(new java.time.LocalDateTime().now());
        profile.setPersonaType(analyzePersonaType(profile));
        
        return userProfileRepository.save(profile);
    }
    
    @Transactional
    public void recordServiceProvided(Long userId) {
        UserProfile profile = getOrCreateByUserId(userId);
        profile.setTotalServicesProvided(profile.getTotalServicesProvided() + 1);
        updatePersonaAndSave(profile);
    }
    
    @Transactional
    public void recordServiceConsumed(Long userId) {
        UserProfile profile = getOrCreateByUserId(userId);
        profile.setTotalServicesConsumed(profile.getTotalServicesConsumed() + 1);
        updatePersonaAndSave(profile);
    }
    
    @Transactional
    public void recordDonation(Long userId, Double amount) {
        UserProfile profile = getOrCreateByUserId(userId);
        profile.setTotalDonations(profile.getTotalDonations() + 1);
        profile.setTotalDonationAmount(profile.getTotalDonationAmount() + amount);
        updatePersonaAndSave(profile);
    }
    
    @Transactional
    public void updateRating(Long userId, Double newRating) {
        UserProfile profile = getOrCreateByUserId(userId);
        int totalServices = profile.getTotalServicesProvided() + profile.getTotalServicesConsumed();
        if (totalServices > 0) {
            Double currentRating = profile.getAverageRating();
            Double updatedRating = ((currentRating * (totalServices - 1)) + newRating) / totalServices;
            profile.setAverageRating(Math.min(5.0, Math.max(0.0, updatedRating)));
            userProfileRepository.save(profile);
        }
    }
    
    @Transactional
    public void updateCreditScore(Long userId, int scoreChange) {
        UserProfile profile = getOrCreateByUserId(userId);
        int newScore = profile.getCreditScore() + scoreChange;
        profile.setCreditScore(Math.min(150, Math.max(0, newScore)));
        userProfileRepository.save(profile);
    }
    
    @Transactional
    public void updateRecommendationVector(Long userId, String vectorJson) {
        UserProfile profile = getOrCreateByUserId(userId);
        profile.setRecommendationVectorJson(vectorJson);
        profile.setLastUpdatedAt(new java.time.LocalDateTime().now());
        userProfileRepository.save(profile);
    }
    
    private void updatePersonaAndSave(UserProfile profile) {
        profile.setPersonaType(analyzePersonaType(profile));
        profile.setLastUpdatedAt(new java.time.LocalDateTime().now());
        userProfileRepository.save(profile);
    }
    
    private String analyzePersonaType(UserProfile profile) {
        int servicesProvided = profile.getTotalServicesProvided();
        int servicesConsumed = profile.getTotalServicesConsumed();
        int totalDonations = profile.getTotalDonations();
        Double totalDonationAmount = profile.getTotalDonationAmount();
        
        if (totalDonations >= 5 || totalDonationAmount >= 50) {
            return UserProfile.PersonaType.GIVER.name();
        }
        
        if (servicesProvided >= 10) {
            return UserProfile.PersonaType.PROFESSIONAL.name();
        }
        
        if (servicesProvided >= 3 && servicesConsumed >= 3) {
            return UserProfile.PersonaType.BALANCED.name();
        }
        
        if (servicesProvided > servicesConsumed) {
            return UserProfile.PersonaType.VOLUNTEER.name();
        }
        
        if (servicesConsumed > servicesProvided) {
            return UserProfile.PersonaType.RECEIVER.name();
        }
        
        return UserProfile.PersonaType.LEARNER.name();
    }
    
    @Transactional(readOnly = true)
    public List<UserProfile> getTopDonators(int limit) {
        return userProfileRepository.findTopDonators().stream()
                .limit(limit)
                .toList();
    }
    
    @Transactional(readOnly = true)
    public List<UserProfile> getTopServiceProviders(int limit) {
        return userProfileRepository.findTopServiceProviders().stream()
                .limit(limit)
                .toList();
    }
    
    @Transactional
    public void deleteByUserId(Long userId) {
        userProfileRepository.deleteByUserId(userId);
    }
}
