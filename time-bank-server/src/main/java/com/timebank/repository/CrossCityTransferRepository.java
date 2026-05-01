package com.timebank.repository;

import com.timebank.entity.CrossCityTransfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CrossCityTransferRepository extends JpaRepository<CrossCityTransfer, Long> {
    
    Optional<CrossCityTransfer> findByTransferId(String transferId);
    
    List<CrossCityTransfer> findByFromUserIdOrderByCreatedAtDesc(Long fromUserId);
    
    List<CrossCityTransfer> findByToUserIdOrderByCreatedAtDesc(Long toUserId);
    
    List<CrossCityTransfer> findByFromCityOrderByCreatedAtDesc(String fromCity);
    
    List<CrossCityTransfer> findByToCityOrderByCreatedAtDesc(String toCity);
    
    List<CrossCityTransfer> findByStatusOrderByCreatedAtDesc(String status);
    
    @Query("SELECT t FROM CrossCityTransfer t WHERE t.fromCity = :city OR t.toCity = :city ORDER BY t.createdAt DESC")
    List<CrossCityTransfer> findByCity(@Param("city") String city);
    
    @Query("SELECT t FROM CrossCityTransfer t WHERE t.fromCity = :fromCity AND t.toCity = :toCity ORDER BY t.createdAt DESC")
    List<CrossCityTransfer> findByFromCityAndToCity(@Param("fromCity") String fromCity,
                                                       @Param("toCity") String toCity);
    
    @Query("SELECT t FROM CrossCityTransfer t WHERE (t.fromUserId = :userId OR t.toUserId = :userId) ORDER BY t.createdAt DESC")
    List<CrossCityTransfer> findByUserInvolved(@Param("userId") Long userId);
    
    @Query("SELECT SUM(t.amount) FROM CrossCityTransfer t WHERE t.fromCity = :city AND t.status = 'COMPLETED'")
    Double sumOutgoingAmountByCity(@Param("city") String city);
    
    @Query("SELECT SUM(t.amount) FROM CrossCityTransfer t WHERE t.toCity = :city AND t.status = 'COMPLETED'")
    Double sumIncomingAmountByCity(@Param("city") String city);
    
    @Query("SELECT COUNT(t) FROM CrossCityTransfer t WHERE t.fromCity = :city AND t.status = 'COMPLETED'")
    long countOutgoingTransfersByCity(@Param("city") String city);
    
    @Query("SELECT COUNT(t) FROM CrossCityTransfer t WHERE t.toCity = :city AND t.status = 'COMPLETED'")
    long countIncomingTransfersByCity(@Param("city") String city);
    
    boolean existsByTransferId(String transferId);
}
