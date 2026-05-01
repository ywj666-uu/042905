package com.timebank.repository;

import com.timebank.entity.DigitalCNYTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DigitalCNYTransactionRepository extends JpaRepository<DigitalCNYTransaction, Long> {
    
    Optional<DigitalCNYTransaction> findByTransactionId(String transactionId);
    
    Optional<DigitalCNYTransaction> findByCrossCityTransferId(String crossCityTransferId);
    
    List<DigitalCNYTransaction> findByFromUserIdOrderByCreatedAtDesc(Long fromUserId);
    
    List<DigitalCNYTransaction> findByToUserIdOrderByCreatedAtDesc(Long toUserId);
    
    List<DigitalCNYTransaction> findByStatusOrderByCreatedAtDesc(String status);
    
    List<DigitalCNYTransaction> findByTransactionTypeOrderByCreatedAtDesc(String transactionType);
    
    @Query("SELECT t FROM DigitalCNYTransaction t WHERE (t.fromUserId = :userId OR t.toUserId = :userId) ORDER BY t.createdAt DESC")
    List<DigitalCNYTransaction> findByUserInvolved(@Param("userId") Long userId);
    
    @Query("SELECT t FROM DigitalCNYTransaction t WHERE t.fromCity = :city OR t.toCity = :city ORDER BY t.createdAt DESC")
    List<DigitalCNYTransaction> findByCity(@Param("city") String city);
    
    @Query("SELECT t FROM DigitalCNYTransaction t WHERE t.status IN :statuses ORDER BY t.createdAt DESC")
    List<DigitalCNYTransaction> findByStatuses(@Param("statuses") List<String> statuses);
    
    @Query("SELECT SUM(t.amount) FROM DigitalCNYTransaction t WHERE t.status = 'COMPLETED' AND t.fromCity = :city")
    Double sumOutgoingAmountByCity(@Param("city") String city);
    
    @Query("SELECT SUM(t.amount) FROM DigitalCNYTransaction t WHERE t.status = 'COMPLETED' AND t.toCity = :city")
    Double sumIncomingAmountByCity(@Param("city") String city);
    
    @Query("SELECT COUNT(t) FROM DigitalCNYTransaction t WHERE t.status = 'COMPLETED' AND t.fromCity = :city")
    long countOutgoingByCity(@Param("city") String city);
    
    @Query("SELECT COUNT(t) FROM DigitalCNYTransaction t WHERE t.status = 'COMPLETED' AND t.toCity = :city")
    long countIncomingByCity(@Param("city") String city);
    
    boolean existsByTransactionId(String transactionId);
    
    boolean existsByCrossCityTransferId(String crossCityTransferId);
}
