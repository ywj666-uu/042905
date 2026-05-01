package com.timebank.service;

import com.timebank.entity.Beneficiary;
import com.timebank.entity.Donation;
import com.timebank.entity.User;
import com.timebank.exception.ResourceNotFoundException;
import com.timebank.repository.BeneficiaryRepository;
import com.timebank.repository.DonationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DonationService {
    
    private static final Logger logger = LoggerFactory.getLogger(DonationService.class);
    
    @Autowired
    private DonationRepository donationRepository;
    
    @Autowired
    private BeneficiaryRepository beneficiaryRepository;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private TransactionService transactionService;
    
    public Donation findById(Long id) {
        return donationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("捐赠记录不存在，ID: " + id));
    }
    
    public Beneficiary findBeneficiaryById(Long id) {
        return beneficiaryRepository.findActiveById(id)
            .orElseThrow(() -> new ResourceNotFoundException("受助对象不存在，ID: " + id));
    }
    
    @Transactional
    public Donation createTimeDonation(Long donorId, Double timeAmount, Long beneficiaryId, 
                                        String beneficiaryType, String beneficiaryName, 
                                        String message, Boolean anonymous) {
        User donor = userService.findById(donorId);
        
        if (donor.getTimeBalance() < timeAmount) {
            throw new RuntimeException("时间币余额不足");
        }
        
        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setDonationType("time");
        donation.setTimeAmount(timeAmount);
        donation.setBeneficiaryType(beneficiaryType);
        donation.setBeneficiaryName(beneficiaryName);
        donation.setBeneficiaryId(beneficiaryId);
        donation.setDonorMessage(message);
        donation.setAnonymous(anonymous != null ? anonymous : false);
        donation.setStatus("pending");
        donation.setApprovalStatus("pending");
        
        Donation savedDonation = donationRepository.save(donation);
        
        userService.updateTimeBalance(donorId, -timeAmount);
        
        savedDonation.setStatus("completed");
        savedDonation.setApprovalStatus("approved");
        savedDonation.setApprovedAt(LocalDateTime.now());
        
        Donation finalDonation = donationRepository.save(savedDonation);
        
        if (beneficiaryId != null) {
            Beneficiary beneficiary = findBeneficiaryById(beneficiaryId);
            beneficiary.addDonation(timeAmount);
            beneficiaryRepository.save(beneficiary);
        }
        
        transactionService.createTransaction(
            donor, null, "donation", -timeAmount,
            donor.getTimeBalance() + timeAmount, donor.getTimeBalance(),
            "爱心捐赠：" + beneficiaryName,
            beneficiaryId
        );
        
        logger.info("时间捐赠成功，捐赠者ID: {}, 金额: {}, 受助者: {}", donorId, timeAmount, beneficiaryName);
        
        return finalDonation;
    }
    
    @Transactional
    public Donation createItemDonation(Long donorId, String itemName, String itemDescription,
                                        String itemImageUrl, String itemCondition, Long beneficiaryId,
                                        String beneficiaryType, String beneficiaryName, String message,
                                        Boolean anonymous, String pickupLocation, LocalDateTime pickupTime) {
        User donor = userService.findById(donorId);
        
        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setDonationType("item");
        donation.setItemName(itemName);
        donation.setItemDescription(itemDescription);
        donation.setItemImageUrl(itemImageUrl);
        donation.setItemCondition(itemCondition);
        donation.setBeneficiaryType(beneficiaryType);
        donation.setBeneficiaryName(beneficiaryName);
        donation.setBeneficiaryId(beneficiaryId);
        donation.setDonorMessage(message);
        donation.setAnonymous(anonymous != null ? anonymous : false);
        donation.setPickupLocation(pickupLocation);
        donation.setPickupTime(pickupTime);
        donation.setStatus("pending");
        donation.setApprovalStatus("pending");
        
        Donation savedDonation = donationRepository.save(donation);
        
        logger.info("物品捐赠创建成功，捐赠者ID: {}, 物品: {}", donorId, itemName);
        
        return savedDonation;
    }
    
    @Transactional
    public Donation approveDonation(Long donationId, Long approverId) {
        Donation donation = findById(donationId);
        
        if (!"pending".equals(donation.getApprovalStatus())) {
            throw new RuntimeException("该捐赠已审核过");
        }
        
        User approver = userService.findById(approverId);
        donation.setApprovedBy(approver);
        donation.setApprovedAt(LocalDateTime.now());
        donation.setApprovalStatus("approved");
        
        return donationRepository.save(donation);
    }
    
    @Transactional
    public Donation rejectDonation(Long donationId, Long approverId, String reason) {
        Donation donation = findById(donationId);
        
        if (!"pending".equals(donation.getApprovalStatus())) {
            throw new RuntimeException("该捐赠已审核过");
        }
        
        User approver = userService.findById(approverId);
        donation.setApprovedBy(approver);
        donation.setApprovedAt(LocalDateTime.now());
        donation.setApprovalStatus("rejected");
        donation.setStatus("cancelled");
        
        if ("time".equals(donation.getDonationType())) {
            userService.updateTimeBalance(donation.getDonor().getId(), donation.getTimeAmount());
        }
        
        return donationRepository.save(donation);
    }
    
    @Transactional
    public Donation completeItemDonation(Long donationId) {
        Donation donation = findById(donationId);
        
        if (!"item".equals(donation.getDonationType())) {
            throw new RuntimeException("只能完成物品捐赠");
        }
        
        if ("completed".equals(donation.getStatus())) {
            throw new RuntimeException("该捐赠已完成");
        }
        
        donation.setStatus("completed");
        donation.setDeliveredAt(LocalDateTime.now());
        donation.setDeliveryStatus("delivered");
        
        return donationRepository.save(donation);
    }
    
    @Transactional
    public Donation updateBeneficiaryFeedback(Long donationId, String feedback) {
        Donation donation = findById(donationId);
        
        if (!"completed".equals(donation.getStatus())) {
            throw new RuntimeException("只能对已完成的捐赠添加反馈");
        }
        
        donation.setBeneficiaryFeedback(feedback);
        return donationRepository.save(donation);
    }
    
    public List<Donation> getDonationsByDonor(Long donorId) {
        User donor = userService.findById(donorId);
        return donationRepository.findByDonorOrderByCreatedAtDesc(donor);
    }
    
    public List<Donation> getPublicCompletedDonations() {
        return donationRepository.findPublicCompletedDonations();
    }
    
    @Cacheable(value = "recentDonations", key = "#limit")
    public List<Donation> getRecentCompletedDonations(int limit) {
        return donationRepository.findRecentCompletedDonations(limit);
    }
    
    public List<Donation> getPendingApproval() {
        return donationRepository.findPendingApproval();
    }
    
    public List<Donation> getDonationsByBeneficiary(Long beneficiaryId) {
        return donationRepository.findByBeneficiaryId(beneficiaryId);
    }
    
    public List<Donation> searchDonations(String keyword) {
        return donationRepository.searchDonations(keyword);
    }
    
    public List<Beneficiary> getAllActiveBeneficiaries() {
        return beneficiaryRepository.findByActiveTrueOrderByPriorityDescCreatedAtDesc();
    }
    
    public List<Beneficiary> getFeaturedBeneficiaries() {
        return beneficiaryRepository.findFeaturedBeneficiaries();
    }
    
    public List<Beneficiary> getBeneficiariesByType(String type) {
        return beneficiaryRepository.findByTypeAndActiveTrueOrderByPriorityDesc(type);
    }
    
    public List<Beneficiary> searchBeneficiaries(String keyword) {
        return beneficiaryRepository.searchBeneficiaries(keyword);
    }
    
    public List<String> getAllBeneficiaryTypes() {
        return beneficiaryRepository.findAllTypes();
    }
    
    @Transactional
    public Beneficiary createBeneficiary(Beneficiary beneficiary) {
        beneficiary.setActive(true);
        beneficiary.setTotalReceived(0.0);
        beneficiary.setDonationCount(0);
        
        if (beneficiary.getPriority() == null) {
            beneficiary.setPriority(0);
        }
        if (beneficiary.getFeatured() == null) {
            beneficiary.setFeatured(false);
        }
        
        return beneficiaryRepository.save(beneficiary);
    }
    
    @Transactional
    public Beneficiary updateBeneficiary(Long id, Beneficiary beneficiaryUpdate) {
        Beneficiary beneficiary = findBeneficiaryById(id);
        
        if (beneficiaryUpdate.getName() != null) {
            beneficiary.setName(beneficiaryUpdate.getName());
        }
        if (beneficiaryUpdate.getType() != null) {
            beneficiary.setType(beneficiaryUpdate.getType());
        }
        if (beneficiaryUpdate.getDescription() != null) {
            beneficiary.setDescription(beneficiaryUpdate.getDescription());
        }
        if (beneficiaryUpdate.getImageUrl() != null) {
            beneficiary.setImageUrl(beneficiaryUpdate.getImageUrl());
        }
        if (beneficiaryUpdate.getContactPerson() != null) {
            beneficiary.setContactPerson(beneficiaryUpdate.getContactPerson());
        }
        if (beneficiaryUpdate.getContactPhone() != null) {
            beneficiary.setContactPhone(beneficiaryUpdate.getContactPhone());
        }
        if (beneficiaryUpdate.getAddress() != null) {
            beneficiary.setAddress(beneficiaryUpdate.getAddress());
        }
        if (beneficiaryUpdate.getNeedsDescription() != null) {
            beneficiary.setNeedsDescription(beneficiaryUpdate.getNeedsDescription());
        }
        if (beneficiaryUpdate.getPriority() != null) {
            beneficiary.setPriority(beneficiaryUpdate.getPriority());
        }
        if (beneficiaryUpdate.getFeatured() != null) {
            beneficiary.setFeatured(beneficiaryUpdate.getFeatured());
        }
        
        return beneficiaryRepository.save(beneficiary);
    }
    
    @Transactional
    public void deactivateBeneficiary(Long id) {
        Beneficiary beneficiary = findBeneficiaryById(id);
        beneficiary.setActive(false);
        beneficiaryRepository.save(beneficiary);
    }
    
    public Double getTotalTimeDonated() {
        Double total = donationRepository.sumTotalTimeDonations();
        return total != null ? total : 0.0;
    }
    
    public Long getTotalDonationsCount() {
        return donationRepository.count();
    }
    
    public Long getActiveBeneficiariesCount() {
        return beneficiaryRepository.countActiveBeneficiaries();
    }
    
    public List<String> getAllBeneficiaryTypeList() {
        return donationRepository.findAllBeneficiaryTypes();
    }
}
