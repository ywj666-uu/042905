package com.timebank.controller;

import com.timebank.common.ApiResponse;
import com.timebank.dto.OrderDTO;
import com.timebank.entity.Order;
import com.timebank.security.UserPrincipal;
import com.timebank.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<OrderDTO>> createOrder(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody OrderDTO orderDTO) {
        Order order = orderService.createOrder(orderDTO, userPrincipal.getId());
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("订单创建成功", mapToDTO(order)));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderDTO>> getOrderById(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        Order order = orderService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(mapToDTO(order)));
    }
    
    @PutMapping("/{id}/accept")
    public ResponseEntity<ApiResponse<OrderDTO>> acceptOrder(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        Order order = orderService.acceptOrder(id, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success("已接受订单", mapToDTO(order)));
    }
    
    @PutMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<OrderDTO>> completeOrder(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        Order order = orderService.completeOrder(id, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success("订单已完成，时间币已转账", mapToDTO(order)));
    }
    
    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderDTO>> cancelOrder(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        Order order = orderService.cancelOrder(id, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success("订单已取消", mapToDTO(order)));
    }
    
    @PostMapping("/{id}/rate-provider")
    public ResponseEntity<ApiResponse<OrderDTO>> rateProvider(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id,
            @RequestBody Map<String, Object> ratingData) {
        Integer rating = (Integer) ratingData.get("rating");
        String comment = (String) ratingData.get("comment");
        Order order = orderService.rateProvider(id, rating, comment, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success("评价成功", mapToDTO(order)));
    }
    
    @PostMapping("/{id}/rate-consumer")
    public ResponseEntity<ApiResponse<OrderDTO>> rateConsumer(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id,
            @RequestBody Map<String, Object> ratingData) {
        Integer rating = (Integer) ratingData.get("rating");
        String comment = (String) ratingData.get("comment");
        Order order = orderService.rateConsumer(id, rating, comment, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success("评价成功", mapToDTO(order)));
    }
    
    @GetMapping("/my/consumer")
    public ResponseEntity<ApiResponse<List<OrderDTO>>> getMyConsumerOrders(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(required = false) String status) {
        List<Order> orders;
        if (status != null && !status.isEmpty()) {
            orders = orderService.getOrdersByConsumerAndStatus(userPrincipal.getId(), status);
        } else {
            orders = orderService.getOrdersByConsumer(userPrincipal.getId());
        }
        List<OrderDTO> dtos = orders.stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(dtos));
    }
    
    @GetMapping("/my/provider")
    public ResponseEntity<ApiResponse<List<OrderDTO>>> getMyProviderOrders(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(required = false) String status) {
        List<Order> orders;
        if (status != null && !status.isEmpty()) {
            orders = orderService.getOrdersByProviderAndStatus(userPrincipal.getId(), status);
        } else {
            orders = orderService.getOrdersByProvider(userPrincipal.getId());
        }
        List<OrderDTO> dtos = orders.stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(dtos));
    }
    
    private OrderDTO mapToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setServiceId(order.getService().getId());
        dto.setServiceTitle(order.getService().getTitle());
        dto.setConsumerId(order.getConsumer().getId());
        dto.setConsumerName(order.getConsumer().getNickname() != null ? 
            order.getConsumer().getNickname() : order.getConsumer().getUsername());
        dto.setProviderId(order.getService().getProvider().getId());
        dto.setProviderName(order.getService().getProvider().getNickname() != null ? 
            order.getService().getProvider().getNickname() : order.getService().getProvider().getUsername());
        dto.setTimeAmount(order.getTimeAmount());
        dto.setServiceDate(order.getServiceDate());
        dto.setServiceLocation(order.getServiceLocation());
        dto.setContactPhone(order.getContactPhone());
        dto.setRemark(order.getRemark());
        dto.setStatus(order.getStatus());
        dto.setProviderRating(order.getProviderRating());
        dto.setConsumerRating(order.getConsumerRating());
        dto.setProviderComment(order.getProviderComment());
        dto.setConsumerComment(order.getConsumerComment());
        dto.setCreatedAt(order.getCreatedAt());
        return dto;
    }
}
