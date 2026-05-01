package com.timebank.repository;

import com.timebank.entity.ARTreasure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ARTreasureRepository extends JpaRepository<ARTreasure, Long> {
    
    List<ARTreasure> findByTreasureHuntIdOrderByHuntOrderAsc(Long huntId);
    
    List<ARTreasure> findByTreasureHuntIdAndIsFoundFalseOrderByHuntOrderAsc(Long huntId);
    
    List<ARTreasure> findByTreasureHuntIdAndIsFoundTrueOrderByFoundAtDesc(Long huntId);
    
    List<ARTreasure> findByFoundByIdOrderByFoundAtDesc(Long foundById);
    
    List<ARTreasure> findByTreasureHuntIdAndRarityOrderByHuntOrderAsc(Long huntId, String rarity);
    
    @Query("SELECT t FROM ARTreasure t WHERE t.treasureHunt.id = :huntId " +
           "AND t.latitude BETWEEN :minLat AND :maxLat " +
           "AND t.longitude BETWEEN :minLng AND :maxLng " +
           "AND t.isFound = false")
    List<ARTreasure> findNearbyTreasures(@Param("huntId") Long huntId,
                                          @Param("minLat") Double minLat,
                                          @Param("maxLat") Double maxLat,
                                          @Param("minLng") Double minLng,
                                          @Param("maxLng") Double maxLng);
    
    @Query("SELECT t FROM ARTreasure t WHERE t.treasureHunt.id = :huntId AND t.isHidden = false AND t.isFound = false")
    List<ARTreasure> findVisibleTreasuresInHunt(@Param("huntId") Long huntId);
    
    @Query("SELECT COUNT(t) FROM ARTreasure t WHERE t.treasureHunt.id = :huntId AND t.isFound = true")
    long countFoundTreasuresInHunt(@Param("huntId") Long huntId);
    
    @Query("SELECT COUNT(t) FROM ARTreasure t WHERE t.treasureHunt.id = :huntId")
    long countTotalTreasuresInHunt(@Param("huntId") Long huntId);
    
    @Query("SELECT SUM(t.rewardAmount) FROM ARTreasure t WHERE t.treasureHunt.id = :huntId AND t.isFound = true")
    Double sumRewardsInHunt(@Param("huntId") Long huntId);
    
    Optional<ARTreasure> findByTreasureHuntIdAndHuntOrder(Long huntId, Integer huntOrder);
}
