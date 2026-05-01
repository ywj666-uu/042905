package com.timebank.repository;

import com.timebank.entity.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {
    
    List<Recommendation> findByUserIdOrderByScoreDesc(Long userId);
    
    List<Recommendation> findByUserIdAndRecommendationTypeOrderByScoreDesc(Long userId, String recommendationType);
    
    List<Recommendation> findByUserIdAndTargetTypeOrderByScoreDesc(Long userId, String targetType);
    
    List<Recommendation> findByUserIdAndIsDisplayedFalseOrderByScoreDesc(Long userId);
    
    List<Recommendation> findByUserIdAndIsClickedFalseOrderByScoreDesc(Long userId);
    
    @Query("SELECT r FROM Recommendation r WHERE r.userId = :userId AND r.createdAt >= :since ORDER BY r.score DESC")
    List<Recommendation> findRecentRecommendations(@Param("userId") Long userId, @Param("since") java.time.LocalDateTime since);
    
    @Query("SELECT r FROM Recommendation r WHERE r.userId = :userId AND r.recommendationType IN :types ORDER BY r.score DESC LIMIT :limit")
    List<Recommendation> findTopByUserIdAndTypes(@Param("userId") Long userId, 
                                                    @Param("types") List<String> types,
                                                    @Param("limit") int limit);
    
    void deleteByUserId(Long userId);
}
