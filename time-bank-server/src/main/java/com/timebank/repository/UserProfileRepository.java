package com.timebank.repository;

import com.timebank.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    
    Optional<UserProfile> findByUserId(Long userId);
    
    Optional<UserProfile> findByUserUsername(String username);
    
    List<UserProfile> findByPersonaType(String personaType);
    
    @Query("SELECT up FROM UserProfile up WHERE up.creditScore >= :minScore ORDER BY up.creditScore DESC")
    List<UserProfile> findByCreditScoreGreaterThanEqualOrderByCreditScoreDesc(@Param("minScore") Integer minScore);
    
    @Query("SELECT up FROM UserProfile up WHERE up.totalDonations > 0 ORDER BY up.totalDonations DESC")
    List<UserProfile> findTopDonators();
    
    @Query("SELECT up FROM UserProfile up WHERE up.totalServicesProvided > 0 ORDER BY up.totalServicesProvided DESC")
    List<UserProfile> findTopServiceProviders();
    
    boolean existsByUserId(Long userId);
    
    void deleteByUserId(Long userId);
}
