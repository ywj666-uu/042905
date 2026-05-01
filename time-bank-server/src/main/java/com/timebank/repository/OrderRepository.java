package com.timebank.repository;

import com.timebank.entity.Order;
import com.timebank.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    List<Order> findByConsumerOrderByCreatedAtDesc(User consumer);
    
    List<Order> findByServiceProviderOrderByCreatedAtDesc(User provider);
    
    List<Order> findByStatusOrderByCreatedAtDesc(String status);
    
    List<Order> findByConsumerAndStatusOrderByCreatedAtDesc(User consumer, String status);
    
    List<Order> findByServiceProviderAndStatusOrderByCreatedAtDesc(User provider, String status);
}
