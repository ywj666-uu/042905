package com.timebank.service;

import com.timebank.entity.Order;
import com.timebank.entity.Transaction;
import com.timebank.entity.User;
import com.timebank.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TransactionService {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private UserService userService;
    
    @Transactional
    public Transaction createTransaction(User user, Order order, String transactionType, 
                                         Double timeAmount, Double balanceBefore, 
                                         Double balanceAfter, String description, 
                                         Long relatedUserId) {
        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setOrder(order);
        transaction.setTransactionType(transactionType);
        transaction.setTimeAmount(timeAmount);
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setDescription(description);
        transaction.setRelatedUserId(relatedUserId);
        
        return transactionRepository.save(transaction);
    }
    
    public List<Transaction> getTransactionsByUser(Long userId) {
        User user = userService.findById(userId);
        return transactionRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    public List<Transaction> getTransactionsByUserAndType(Long userId, String transactionType) {
        User user = userService.findById(userId);
        return transactionRepository.findByUserAndTransactionTypeOrderByCreatedAtDesc(user, transactionType);
    }
}
