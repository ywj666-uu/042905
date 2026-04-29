package com.timebank.service;

import com.timebank.entity.SkillFusionMember;
import com.timebank.entity.SkillFusionTask;
import com.timebank.entity.SkillRequirement;
import com.timebank.entity.User;
import com.timebank.exception.ResourceNotFoundException;
import com.timebank.repository.SkillFusionMemberRepository;
import com.timebank.repository.SkillFusionTaskRepository;
import com.timebank.repository.SkillRequirementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SkillFusionService {
    
    @Autowired
    private SkillFusionTaskRepository taskRepository;
    
    @Autowired
    private SkillFusionMemberRepository memberRepository;
    
    @Autowired
    private SkillRequirementRepository requirementRepository;
    
    @Autowired
    private UserService userService;
    
    public SkillFusionTask findTaskById(Long id) {
        return taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("技能融合任务不存在，ID: " + id));
    }
    
    @Transactional
    public SkillFusionTask createTask(SkillFusionTask task, Long publisherId) {
        User publisher = userService.findById(publisherId);
        task.setPublisher(publisher);
        task.setStatus("recruiting");
        task.setCurrentMembers(0);
        
        if (task.getMinMembers() == null || task.getMinMembers() < 2) {
            task.setMinMembers(2);
        }
        if (task.getMaxMembers() == null || task.getMaxMembers() < task.getMinMembers()) {
            task.setMaxMembers(10);
        }
        
        SkillFusionTask savedTask = taskRepository.save(task);
        
        if (task.getSkillRequirements() != null) {
            for (SkillRequirement requirement : task.getSkillRequirements()) {
                requirement.setFusionTask(savedTask);
                requirementRepository.save(requirement);
            }
        }
        
        return savedTask;
    }
    
    @Transactional
    public SkillFusionMember joinTask(Long taskId, Long userId, String skillContribution) {
        SkillFusionTask task = findTaskById(taskId);
        
        if (!"recruiting".equals(task.getStatus())) {
            throw new RuntimeException("任务不在招募中");
        }
        
        if (task.isFull()) {
            throw new RuntimeException("任务成员已满");
        }
        
        if (task.getPublisher().getId().equals(userId)) {
            throw new RuntimeException("发布者不能加入自己发布的任务");
        }
        
        User user = userService.findById(userId);
        
        Optional<SkillFusionMember> existingMember = memberRepository.findByTaskAndUser(task, user);
        if (existingMember.isPresent()) {
            throw new RuntimeException("您已加入该任务");
        }
        
        SkillFusionMember member = new SkillFusionMember();
        member.setFusionTask(task);
        member.setUser(user);
        member.setSkillContribution(skillContribution);
        member.setWeight(1.0);
        member.setStatus("active");
        
        SkillFusionMember savedMember = memberRepository.save(member);
        
        task.setCurrentMembers(task.getCurrentMembers() + 1);
        taskRepository.save(task);
        
        return savedMember;
    }
    
    @Transactional
    public void leaveTask(Long taskId, Long userId) {
        SkillFusionTask task = findTaskById(taskId);
        
        if (!"recruiting".equals(task.getStatus())) {
            throw new RuntimeException("任务已开始，无法退出");
        }
        
        User user = userService.findById(userId);
        
        SkillFusionMember member = memberRepository.findByTaskAndUser(task, user)
            .orElseThrow(() -> new RuntimeException("您未加入该任务"));
        
        memberRepository.delete(member);
        
        task.setCurrentMembers(task.getCurrentMembers() - 1);
        taskRepository.save(task);
    }
    
    @Transactional
    public SkillFusionTask startTask(Long taskId, Long publisherId) {
        SkillFusionTask task = findTaskById(taskId);
        
        if (!task.getPublisher().getId().equals(publisherId)) {
            throw new RuntimeException("只有发布者可以启动任务");
        }
        
        if (!"recruiting".equals(task.getStatus())) {
            throw new RuntimeException("任务状态不正确");
        }
        
        if (!task.canStart()) {
            throw new RuntimeException("成员数量不足，无法启动任务（需要至少 " + task.getMinMembers() + " 人）");
        }
        
        task.setStatus("in_progress");
        return taskRepository.save(task);
    }
    
    @Transactional
    public SkillFusionTask completeTask(Long taskId, Long publisherId) {
        SkillFusionTask task = findTaskById(taskId);
        
        if (!task.getPublisher().getId().equals(publisherId)) {
            throw new RuntimeException("只有发布者可以完成任务");
        }
        
        if (!"in_progress".equals(task.getStatus())) {
            throw new RuntimeException("任务状态不正确");
        }
        
        List<SkillFusionMember> activeMembers = memberRepository.findActiveMembersByTask(task);
        
        if (activeMembers.isEmpty()) {
            throw new RuntimeException("没有活跃成员");
        }
        
        distributeRewards(task, activeMembers);
        
        task.setStatus("completed");
        return taskRepository.save(task);
    }
    
    private void distributeRewards(SkillFusionTask task, List<SkillFusionMember> members) {
        double totalWeight = members.stream()
            .mapToDouble(m -> m.getWeight() != null ? m.getWeight() : 1.0)
            .sum();
        
        double totalReward = task.getTotalReward();
        
        User publisher = task.getPublisher();
        userService.updateTimeBalance(publisher.getId(), -totalReward);
        
        for (SkillFusionMember member : members) {
            double weight = member.getWeight() != null ? member.getWeight() : 1.0;
            double reward = (weight / totalWeight) * totalReward;
            
            member.setRewardAmount(reward);
            member.setStatus("completed");
            memberRepository.save(member);
            
            userService.updateTimeBalance(member.getUser().getId(), reward);
        }
    }
    
    @Transactional
    public SkillFusionMember updateMemberWeight(Long taskId, Long memberId, Double newWeight, Long publisherId) {
        SkillFusionTask task = findTaskById(taskId);
        
        if (!task.getPublisher().getId().equals(publisherId)) {
            throw new RuntimeException("只有发布者可以调整权重");
        }
        
        if (!"recruiting".equals(task.getStatus()) && !"in_progress".equals(task.getStatus())) {
            throw new RuntimeException("任务状态不允许调整权重");
        }
        
        SkillFusionMember member = memberRepository.findById(memberId)
            .orElseThrow(() -> new ResourceNotFoundException("成员不存在"));
        
        if (!member.getFusionTask().getId().equals(taskId)) {
            throw new RuntimeException("成员不属于该任务");
        }
        
        member.setWeight(newWeight);
        return memberRepository.save(member);
    }
    
    public List<SkillFusionTask> getRecruitingTasks() {
        return taskRepository.findRecruitingTasks();
    }
    
    public List<SkillFusionTask> getActiveTasks() {
        return taskRepository.findActiveTasks();
    }
    
    public List<SkillFusionTask> getTasksByPublisher(Long publisherId) {
        User publisher = userService.findById(publisherId);
        return taskRepository.findByPublisherOrderByCreatedAtDesc(publisher);
    }
    
    public List<SkillFusionMember> getMembersByTask(Long taskId) {
        SkillFusionTask task = findTaskById(taskId);
        return memberRepository.findByFusionTaskOrderByJoinedAtAsc(task);
    }
    
    public List<SkillFusionMember> getTasksByUser(Long userId) {
        User user = userService.findById(userId);
        return memberRepository.findByUserOrderByJoinedAtDesc(user);
    }
    
    public List<SkillFusionTask> searchTasks(String keyword) {
        return taskRepository.searchTasks(keyword);
    }
    
    @Transactional
    public SkillRequirement addSkillRequirement(Long taskId, SkillRequirement requirement, Long publisherId) {
        SkillFusionTask task = findTaskById(taskId);
        
        if (!task.getPublisher().getId().equals(publisherId)) {
            throw new RuntimeException("只有发布者可以添加技能需求");
        }
        
        if (!"recruiting".equals(task.getStatus())) {
            throw new RuntimeException("任务已开始，无法添加技能需求");
        }
        
        requirement.setFusionTask(task);
        return requirementRepository.save(requirement);
    }
    
    @Transactional
    public void removeSkillRequirement(Long taskId, Long requirementId, Long publisherId) {
        SkillFusionTask task = findTaskById(taskId);
        
        if (!task.getPublisher().getId().equals(publisherId)) {
            throw new RuntimeException("只有发布者可以移除技能需求");
        }
        
        if (!"recruiting".equals(task.getStatus())) {
            throw new RuntimeException("任务已开始，无法移除技能需求");
        }
        
        requirementRepository.deleteById(requirementId);
    }
    
    public List<SkillRequirement> getSkillRequirements(Long taskId) {
        SkillFusionTask task = findTaskById(taskId);
        return requirementRepository.findByFusionTaskOrderByPriorityDesc(task);
    }
}
