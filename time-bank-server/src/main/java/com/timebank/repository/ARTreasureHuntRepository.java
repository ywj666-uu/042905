package com.timebank.repository;

import com.timebank.entity.ARTreasureHunt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ARTreasureHuntRepository extends JpaRepository<ARTreasureHunt, Long> {
    
    List<ARTreasureHunt> findByCityOrderByCreatedAtDesc(String city);
    
    List<ARTreasureHunt> findByStatusOrderByCreatedAtDesc(String status);
    
    List<ARTreasureHunt> findByCityAndStatusOrderByCreatedAtDesc(String city, String status);
    
    List<ARTreasureHunt> findByCreatedByIdOrderByCreatedAtDesc(Long createdById);
    
    @Query("SELECT h FROM ARTreasureHunt h WHERE h.status = 'ACTIVE' AND h.city = :city ORDER BY h.createdAt DESC")
    List<ARTreasureHunt> findActiveHuntsInCity(@Param("city") String city);
    
    @Query("SELECT h FROM ARTreasureHunt h WHERE h.status = 'ACTIVE' " +
           "AND h.centerLatitude BETWEEN :minLat AND :maxLat " +
           "AND h.centerLongitude BETWEEN :minLng AND :maxLng")
    List<ARTreasureHunt> findActiveHuntsInArea(@Param("minLat") Double minLat,
                                                 @Param("maxLat") Double maxLat,
                                                 @Param("minLng") Double minLng,
                                                 @Param("maxLng") Double maxLng);
    
    @Query("SELECT h FROM ARTreasureHunt h WHERE h.huntType = :huntType AND h.status = 'ACTIVE' ORDER BY h.createdAt DESC")
    List<ARTreasureHunt> findActiveHuntsByType(@Param("huntType") String huntType);
    
    @Query("SELECT COUNT(h) FROM ARTreasureHunt h WHERE h.city = :city AND h.status = 'ACTIVE'")
    long countActiveHuntsInCity(@Param("city") String city);
}
