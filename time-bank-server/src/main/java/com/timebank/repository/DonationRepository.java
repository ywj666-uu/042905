package com.timebank.repository;

import com.timebank.entity.Donation;
import com.timebank.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DonationRepository extends JpaRepository<Donation, Long> {
    
    List<Donation> findByDonorOrderByCreatedAtDesc(User donor);
    
    List<Donation> findByStatusOrderByCreatedAtDesc(String status);
    
    List<Donation> findByDonationTypeOrderByCreatedAtDesc(String donationType);
    
    List<Donation> findByBeneficiaryTypeOrderByCreatedAtDesc(String beneficiaryType);
    
    @Query("SELECT d FROM Donation d WHERE d.status = 'completed' AND d.anonymous = false ORDER BY d.createdAt DESC")
    List<Donation> findPublicCompletedDonations();
    
    @Query("SELECT d FROM Donation d WHERE d.status = 'completed' ORDER BY d.createdAt DESC LIMIT :limit")
    List<Donation> findRecentCompletedDonations(int limit);
    
    @Query("SELECT d FROM Donation d WHERE d.beneficiaryId = :beneficiaryId ORDER BY d.createdAt DESC")
    List<Donation> findByBeneficiaryId(Long beneficiaryId);
    
    @Query("SELECT SUM(d.timeAmount) FROM Donation d WHERE d.donationType = 'time' AND d.status = 'completed'")
    Double sumTotalTimeDonations();
    
    @Query("SELECT COUNT(d) FROM Donation d WHERE d.donor = :donor AND d.status = 'completed'")
    long countCompletedDonationsByDonor(User donor);
    
    @Query("SELECT SUM(d.timeAmount) FROM Donation d WHERE d.donor = :donor AND d.donationType = 'time' AND d.status = 'completed'")
    Double sumTimeDonationsByDonor(User donor);
    
    @Query("SELECT d FROM Donation d WHERE d.approvalStatus = 'pending' ORDER BY d.createdAt ASC")
    List<Donation> findPendingApproval();
    
    @Query("SELECT d FROM Donation d WHERE d.status = 'completed' AND d.createdAt >= :startTime ORDER BY d.createdAt DESC")
    List<Donation> findRecentDonationsSince(LocalDateTime startTime);
    
    @Query("SELECT d FROM Donation d WHERE (d.itemName LIKE %:keyword% OR d.donorMessage LIKE %:keyword%) AND d.status = 'completed' ORDER BY d.createdAt DESC")
    List<Donation> searchDonations(String keyword);
    
    @Query("SELECT COUNT(d) FROM Donation d WHERE d.createdAt >= :startTime")
    long countDonationsSince(LocalDateTime startTime);
    
    @Query("SELECT DISTINCT d.beneficiaryType FROM Donation d")
    List<String> findAllBeneficiaryTypes();
}
