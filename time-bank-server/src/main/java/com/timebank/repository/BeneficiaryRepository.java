package com.timebank.repository;

import com.timebank.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {
    
    List<Beneficiary> findByActiveTrueOrderByPriorityDescCreatedAtDesc();
    
    List<Beneficiary> findByTypeAndActiveTrueOrderByPriorityDesc(String type);
    
    @Query("SELECT b FROM Beneficiary b WHERE b.active = true AND b.featured = true ORDER BY b.priority DESC")
    List<Beneficiary> findFeaturedBeneficiaries();
    
    @Query("SELECT b FROM Beneficiary b WHERE b.active = true ORDER BY b.totalReceived DESC")
    List<Beneficiary> findByTotalReceivedDesc();
    
    @Query("SELECT b FROM Beneficiary b WHERE b.active = true ORDER BY b.donationCount DESC")
    List<Beneficiary> findByDonationCountDesc();
    
    @Query("SELECT b FROM Beneficiary b WHERE b.active = true AND (b.name LIKE %:keyword% OR b.description LIKE %:keyword%) ORDER BY b.priority DESC")
    List<Beneficiary> searchBeneficiaries(String keyword);
    
    @Query("SELECT SUM(b.totalReceived) FROM Beneficiary b WHERE b.active = true")
    Double sumTotalReceived();
    
    @Query("SELECT SUM(b.donationCount) FROM Beneficiary b WHERE b.active = true")
    Long sumDonationCount();
    
    @Query("SELECT DISTINCT b.type FROM Beneficiary b WHERE b.active = true")
    List<String> findAllTypes();
    
    @Query("SELECT b FROM Beneficiary b WHERE b.id = :id AND b.active = true")
    Optional<Beneficiary> findActiveById(Long id);
    
    @Query("SELECT COUNT(b) FROM Beneficiary b WHERE b.active = true")
    long countActiveBeneficiaries();
    
    @Query("SELECT COUNT(b) FROM Beneficiary b WHERE b.active = true AND b.featured = true")
    long countFeaturedBeneficiaries();
}
