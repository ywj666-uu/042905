package com.timebank.service;

import com.timebank.entity.FutureTask;
import com.timebank.entity.User;
import com.timebank.exception.ResourceNotFoundException;
import com.timebank.repository.FutureTaskRepository;
import com.timebank.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FutureTaskService {
    
    @Autowired
    private FutureTaskRepository futureTaskRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserService userService;
    
    public FutureTask findById(Long id) {
        return futureTaskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("时间期货任务不存在，ID: " + id));
    }
    
    @Transactional
    public FutureTask createTask(FutureTask task, Long publisherId) {
        User publisher = userService.findById(publisherId);
        task.setPublisher(publisher);
        task.setStatus("open");
        task.setCurrentAcceptCount(0);
        
        if (task.getExtraReward() == null) {
            task.setExtraReward(0.0);
        }
        if (task.getUrgencyLevel() == null) {
            task.setUrgencyLevel(1);
        }
        if (task.getMaxAcceptCount() == null) {
            task.setMaxAcceptCount(1);
        }
        
        if (task.getExpireDate() == null && task.getTargetDate() != null) {
            task.setExpireDate(task.getTargetDate().minusDays(1));
        }
        
        return futureTaskRepository.save(task);
    }
    
    @Transactional
    public FutureTask acceptTask(Long taskId, Long userId) {
        FutureTask task = findById(taskId);
        
        if (!"open".equals(task.getStatus())) {
            throw new RuntimeException("任务已被接走或已关闭");
        }
        
        if (task.isExpired()) {
            throw new RuntimeException("任务已过期");
        }
        
        if (task.getCurrentAcceptCount() >= task.getMaxAcceptCount()) {
            throw new RuntimeException("任务已被抢完");
        }
        
        if (task.getPublisher().getId().equals(userId)) {
            throw new RuntimeException("不能接自己发布的任务");
        }
        
        User user = userService.findById(userId);
        task.setAcceptedUser(user);
        task.setCurrentAcceptCount(task.getCurrentAcceptCount() + 1);
        
        if (task.getCurrentAcceptCount() >= task.getMaxAcceptCount()) {
            task.setStatus("accepted");
        }
        
        return futureTaskRepository.save(task);
    }
    
    @Transactional
    public FutureTask completeTask(Long taskId, Long userId) {
        FutureTask task = findById(taskId);
        
        if (!"accepted".equals(task.getStatus())) {
            throw new RuntimeException("任务状态不正确");
        }
        
        if (task.getAcceptedUser() == null || !task.getAcceptedUser().getId().equals(userId)) {
            if (!task.getPublisher().getId().equals(userId)) {
                throw new RuntimeException("无权操作此任务");
            }
        }
        
        task.setStatus("completed");
        
        Double totalReward = task.getTotalReward();
        
        if (task.getAcceptedUser() != null) {
            userService.updateTimeBalance(task.getAcceptedUser().getId(), totalReward);
            userService.updateTimeBalance(task.getPublisher().getId(), -totalReward);
        }
        
        return futureTaskRepository.save(task);
    }
    
    @Transactional
    public FutureTask cancelTask(Long taskId, Long userId) {
        FutureTask task = findById(taskId);
        
        if (!task.getPublisher().getId().equals(userId)) {
            if (task.getAcceptedUser() == null || !task.getAcceptedUser().getId().equals(userId)) {
                throw new RuntimeException("无权取消此任务");
            }
        }
        
        if ("completed".equals(task.getStatus()) || "cancelled".equals(task.getStatus())) {
            throw new RuntimeException("任务状态不可取消");
        }
        
        task.setStatus("cancelled");
        return futureTaskRepository.save(task);
    }
    
    @Transactional
    public FutureTask increaseReward(Long taskId, Double extraAmount, Long publisherId) {
        FutureTask task = findById(taskId);
        
        if (!task.getPublisher().getId().equals(publisherId)) {
            throw new RuntimeException("无权操作此任务");
        }
        
        if (!"open".equals(task.getStatus())) {
            throw new RuntimeException("任务已被接走，无法追加悬赏");
        }
        
        task.setExtraReward((task.getExtraReward() != null ? task.getExtraReward() : 0) + extraAmount);
        return futureTaskRepository.save(task);
    }
    
    @Cacheable(value = "futureTasks", key = "'open'")
    public List<FutureTask> getOpenTasks() {
        return futureTaskRepository.findOpenTasksOrderByUrgency(LocalDateTime.now());
    }
    
    public List<FutureTask> getTasksByPublisher(Long publisherId) {
        User publisher = userService.findById(publisherId);
        return futureTaskRepository.findByPublisherOrderByPublishDateDesc(publisher);
    }
    
    public List<FutureTask> getTasksByAcceptedUser(Long userId) {
        User user = userService.findById(userId);
        return futureTaskRepository.findByAcceptedUserOrderByPublishDateDesc(user);
    }
    
    public List<FutureTask> getUpcomingTasks(int days) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime future = now.plusDays(days);
        return futureTaskRepository.findUpcomingTasks(now, future);
    }
    
    public List<FutureTask> searchTasks(String keyword) {
        return futureTaskRepository.searchTasks(keyword);
    }
    
    public List<FutureTask> getTasksByCategory(String category) {
        return futureTaskRepository.findByCategoryAndStatusOrderByPublishDateDesc(category, "open");
    }
    
    @Transactional
    public void handleExpiredTasks() {
        LocalDateTime now = LocalDateTime.now();
        List<FutureTask> expiredTasks = futureTaskRepository.findExpiredTasks(now);
        
        for (FutureTask task : expiredTasks) {
            if ("open".equals(task.getStatus())) {
                task.setStatus("expired");
                futureTaskRepository.save(task);
            }
        }
    }
    
    public long countOpenTasksByPublisher(Long publisherId) {
        User publisher = userService.findById(publisherId);
        return futureTaskRepository.countOpenTasksByPublisher(publisher);
    }
    
    public long countCompletedTasksByPublisher(Long publisherId) {
        User publisher = userService.findById(publisherId);
        return futureTaskRepository.countCompletedTasksByPublisher(publisher);
    }
}
