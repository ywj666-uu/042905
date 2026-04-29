package com.timebank.repository;

import com.timebank.entity.Service;
import com.timebank.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceRepository extends JpaRepository<Service, Long> {
    
    List<Service> findByStatusOrderByCreatedAtDesc();
    
    List<Service> findByProvider(User provider);
    
    List<Service> findByCategoryAndStatusOrderByCreatedAtDesc(String category, String status);
    
    List<Service> findByStatusOrderByViewCountDesc(String status);
    
    @Query("SELECT s FROM Service s WHERE s.status = 'available' AND (s.title LIKE %?1% OR s.description LIKE %?1%)")
    List<Service> searchServices(String keyword);
    
    @Query("SELECT s FROM Service s WHERE s.status = 'available' ORDER BY s.createdAt DESC")
    List<Service> findRecentServices();
}
