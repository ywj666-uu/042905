package com.timebank.controller;

import com.timebank.common.ApiResponse;
import com.timebank.dto.UserDTO;
import com.timebank.entity.Transaction;
import com.timebank.entity.User;
import com.timebank.security.UserPrincipal;
import com.timebank.service.TransactionService;
import com.timebank.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private TransactionService transactionService;
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDTO>> getUserById(@PathVariable Long id) {
        User user = userService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(mapUserToDTO(user)));
    }
    
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserDTO>> updateCurrentUser(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody UserDTO userDTO) {
        User user = userService.updateUser(userPrincipal.getId(), userDTO);
        return ResponseEntity.ok(ApiResponse.success("更新成功", mapUserToDTO(user)));
    }
    
    @GetMapping("/me/transactions")
    public ResponseEntity<ApiResponse<List<Transaction>>> getMyTransactions(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(required = false) String type) {
        List<Transaction> transactions;
        if (type != null && !type.isEmpty()) {
            transactions = transactionService.getTransactionsByUserAndType(userPrincipal.getId(), type);
        } else {
            transactions = transactionService.getTransactionsByUser(userPrincipal.getId());
        }
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }
    
    @GetMapping("/top/time-balance")
    public ResponseEntity<ApiResponse<List<UserDTO>>> getTopUsersByTimeBalance() {
        List<User> users = userService.getTopUsersByTimeBalance();
        List<UserDTO> userDTOs = users.stream()
            .map(this::mapUserToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(userDTOs));
    }
    
    @GetMapping("/top/credit-score")
    public ResponseEntity<ApiResponse<List<UserDTO>>> getTopUsersByCreditScore() {
        List<User> users = userService.getTopUsersByCreditScore();
        List<UserDTO> userDTOs = users.stream()
            .map(this::mapUserToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(userDTOs));
    }
    
    private UserDTO mapUserToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setNickname(user.getNickname());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setTimeBalance(user.getTimeBalance());
        dto.setCreditScore(user.getCreditScore());
        dto.setTotalServices(user.getTotalServices());
        dto.setTotalOrders(user.getTotalOrders());
        return dto;
    }
}
