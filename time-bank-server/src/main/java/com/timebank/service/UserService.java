package com.timebank.service;

import com.timebank.dto.UserDTO;
import com.timebank.entity.User;
import com.timebank.exception.ResourceNotFoundException;
import com.timebank.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public User findById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("用户不存在，ID: " + id));
    }
    
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + username));
    }
    
    @Transactional
    public User register(UserDTO userDTO) {
        if (userRepository.existsByUsername(userDTO.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new RuntimeException("邮箱已被注册");
        }
        
        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setEmail(userDTO.getEmail());
        user.setPhone(userDTO.getPhone());
        user.setNickname(userDTO.getNickname());
        user.setTimeBalance(0.00);
        user.setCreditScore(100);
        
        return userRepository.save(user);
    }
    
    @Transactional
    public User updateUser(Long userId, UserDTO userDTO) {
        User user = findById(userId);
        
        if (userDTO.getNickname() != null) {
            user.setNickname(userDTO.getNickname());
        }
        if (userDTO.getPhone() != null) {
            user.setPhone(userDTO.getPhone());
        }
        if (userDTO.getEmail() != null && !userDTO.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(userDTO.getEmail())) {
                throw new RuntimeException("邮箱已被使用");
            }
            user.setEmail(userDTO.getEmail());
        }
        if (userDTO.getAvatarUrl() != null) {
            user.setAvatarUrl(userDTO.getAvatarUrl());
        }
        if (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        }
        
        return userRepository.save(user);
    }
    
    @Transactional
    public void updateTimeBalance(Long userId, Double amount) {
        User user = findById(userId);
        user.setTimeBalance(user.getTimeBalance() + amount);
        userRepository.save(user);
    }
    
    @Transactional
    public void updateCreditScore(Long userId, Integer scoreChange) {
        User user = findById(userId);
        int newScore = Math.max(0, Math.min(100, user.getCreditScore() + scoreChange));
        user.setCreditScore(newScore);
        userRepository.save(user);
    }
    
    @Cacheable(value = "topUsers", key = "'timeBalance'")
    public List<User> getTopUsersByTimeBalance() {
        return userRepository.findTop10ByOrderByTimeBalanceDesc();
    }
    
    @Cacheable(value = "topUsers", key = "'creditScore'")
    public List<User> getTopUsersByCreditScore() {
        return userRepository.findTop10ByOrderByCreditScoreDesc();
    }
    
    public boolean checkPassword(User user, String rawPassword) {
        return passwordEncoder.matches(rawPassword, user.getPassword());
    }
}
