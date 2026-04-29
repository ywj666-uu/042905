package com.timebank.service;

import com.timebank.dto.OrderDTO;
import com.timebank.entity.Order;
import com.timebank.entity.Service;
import com.timebank.entity.Transaction;
import com.timebank.entity.User;
import com.timebank.exception.ResourceNotFoundException;
import com.timebank.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ServiceService serviceService;
    
    @Autowired
    private TransactionService transactionService;
    
    public Order findById(Long id) {
        return orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("订单不存在，ID: " + id));
    }
    
    @Transactional
    public Order createOrder(OrderDTO orderDTO, Long consumerId) {
        User consumer = userService.findById(consumerId);
        Service service = serviceService.findById(orderDTO.getServiceId());
        
        if (!"available".equals(service.getStatus())) {
            throw new RuntimeException("该服务暂时不可预约");
        }
        
        Double requiredTime = service.getTimePrice();
        if (consumer.getTimeBalance() < requiredTime) {
            throw new RuntimeException("时间余额不足，请先赚取时间币");
        }
        
        Order order = new Order();
        order.setService(service);
        order.setConsumer(consumer);
        order.setTimeAmount(service.getTimePrice());
        order.setServiceDate(orderDTO.getServiceDate());
        order.setServiceLocation(orderDTO.getServiceLocation());
        order.setContactPhone(orderDTO.getContactPhone());
        order.setRemark(orderDTO.getRemark());
        order.setStatus("pending");
        
        return orderRepository.save(order);
    }
    
    @Transactional
    public Order acceptOrder(Long orderId, Long providerId) {
        Order order = findById(orderId);
        
        if (!order.getService().getProvider().getId().equals(providerId)) {
            throw new RuntimeException("无权处理此订单");
        }
        if (!"pending".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不可接受");
        }
        
        order.setStatus("accepted");
        return orderRepository.save(order);
    }
    
    @Transactional
    public Order completeOrder(Long orderId, Long userId) {
        Order order = findById(orderId);
        
        User consumer = order.getConsumer();
        User provider = order.getService().getProvider();
        
        if (!consumer.getId().equals(userId) && !provider.getId().equals(userId)) {
            throw new RuntimeException("无权处理此订单");
        }
        if (!"accepted".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不可完成");
        }
        
        if (consumer.getTimeBalance() < order.getTimeAmount()) {
            throw new RuntimeException("时间余额不足");
        }
        
        Double timeAmount = order.getTimeAmount();
        
        transactionService.createTransaction(
            consumer, order, "payment", -timeAmount, 
            consumer.getTimeBalance(), consumer.getTimeBalance() - timeAmount,
            "支付服务费用：" + order.getService().getTitle(),
            provider.getId()
        );
        
        transactionService.createTransaction(
            provider, order, "income", timeAmount,
            provider.getTimeBalance(), provider.getTimeBalance() + timeAmount,
            "获得服务收入：" + order.getService().getTitle(),
            consumer.getId()
        );
        
        userService.updateTimeBalance(consumer.getId(), -timeAmount);
        userService.updateTimeBalance(provider.getId(), timeAmount);
        
        consumer.setTotalOrders(consumer.getTotalOrders() + 1);
        provider.setTotalServices(provider.getTotalServices() + 1);
        
        order.setStatus("completed");
        return orderRepository.save(order);
    }
    
    @Transactional
    public Order cancelOrder(Long orderId, Long userId) {
        Order order = findById(orderId);
        
        User consumer = order.getConsumer();
        User provider = order.getService().getProvider();
        
        if (!consumer.getId().equals(userId) && !provider.getId().equals(userId)) {
            throw new RuntimeException("无权取消此订单");
        }
        
        if ("completed".equals(order.getStatus()) || "cancelled".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不可取消");
        }
        
        order.setStatus("cancelled");
        return orderRepository.save(order);
    }
    
    @Transactional
    public Order rateProvider(Long orderId, Integer rating, String comment, Long consumerId) {
        Order order = findById(orderId);
        
        if (!order.getConsumer().getId().equals(consumerId)) {
            throw new RuntimeException("无权评价");
        }
        if (!"completed".equals(order.getStatus())) {
            throw new RuntimeException("只有完成的订单才能评价");
        }
        if (order.getProviderRating() != null) {
            throw new RuntimeException("已评价过");
        }
        
        order.setProviderRating(rating);
        order.setProviderComment(comment);
        
        if (rating >= 4) {
            userService.updateCreditScore(order.getService().getProvider().getId(), 2);
        } else if (rating <= 2) {
            userService.updateCreditScore(order.getService().getProvider().getId(), -2);
        }
        
        return orderRepository.save(order);
    }
    
    @Transactional
    public Order rateConsumer(Long orderId, Integer rating, String comment, Long providerId) {
        Order order = findById(orderId);
        
        if (!order.getService().getProvider().getId().equals(providerId)) {
            throw new RuntimeException("无权评价");
        }
        if (!"completed".equals(order.getStatus())) {
            throw new RuntimeException("只有完成的订单才能评价");
        }
        if (order.getConsumerRating() != null) {
            throw new RuntimeException("已评价过");
        }
        
        order.setConsumerRating(rating);
        order.setConsumerComment(comment);
        
        if (rating >= 4) {
            userService.updateCreditScore(order.getConsumer().getId(), 2);
        } else if (rating <= 2) {
            userService.updateCreditScore(order.getConsumer().getId(), -2);
        }
        
        return orderRepository.save(order);
    }
    
    public List<Order> getOrdersByConsumer(Long consumerId) {
        User consumer = userService.findById(consumerId);
        return orderRepository.findByConsumerOrderByCreatedAtDesc(consumer);
    }
    
    public List<Order> getOrdersByProvider(Long providerId) {
        User provider = userService.findById(providerId);
        return orderRepository.findByServiceProviderOrderByCreatedAtDesc(provider);
    }
    
    public List<Order> getOrdersByConsumerAndStatus(Long consumerId, String status) {
        User consumer = userService.findById(consumerId);
        return orderRepository.findByConsumerAndStatusOrderByCreatedAtDesc(consumer, status);
    }
    
    public List<Order> getOrdersByProviderAndStatus(Long providerId, String status) {
        User provider = userService.findById(providerId);
        return orderRepository.findByServiceProviderAndStatusOrderByCreatedAtDesc(provider, status);
    }
}
