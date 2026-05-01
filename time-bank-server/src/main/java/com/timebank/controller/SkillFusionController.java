package com.timebank.controller;

import com.timebank.common.ApiResponse;
import com.timebank.entity.SkillFusionMember;
import com.timebank.entity.SkillFusionTask;
import com.timebank.entity.SkillRequirement;
import com.timebank.security.UserPrincipal;
import com.timebank.service.SkillFusionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fusion-tasks")
public class SkillFusionController {
    
    @Autowired
    private SkillFusionService skillFusionService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<SkillFusionTask>>> getRecruitingTasks() {
        List<SkillFusionTask> tasks = skillFusionService.getRecruitingTasks();
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
    
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<SkillFusionTask>>> getActiveTasks() {
        List<SkillFusionTask> tasks = skillFusionService.getActiveTasks();
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SkillFusionTask>> getTaskById(@PathVariable Long id) {
        SkillFusionTask task = skillFusionService.findTaskById(id);
        return ResponseEntity.ok(ApiResponse.success(task));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<SkillFusionTask>> createTask(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody SkillFusionTask task) {
        SkillFusionTask createdTask = skillFusionService.createTask(task, principal.getId());
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("任务发布成功", createdTask));
    }
    
    @PostMapping("/{id}/join")
    public ResponseEntity<ApiResponse<SkillFusionMember>> joinTask(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserPrincipal principal) {
        String skillContribution = request.get("skillContribution");
        SkillFusionMember member = skillFusionService.joinTask(id, principal.getId(), skillContribution);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("加入任务成功", member));
    }
    
    @PostMapping("/{id}/leave")
    public ResponseEntity<ApiResponse<Void>> leaveTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        skillFusionService.leaveTask(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("已退出任务", null));
    }
    
    @PostMapping("/{id}/start")
    public ResponseEntity<ApiResponse<SkillFusionTask>> startTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        SkillFusionTask task = skillFusionService.startTask(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("任务已启动", task));
    }
    
    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<SkillFusionTask>> completeTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        SkillFusionTask task = skillFusionService.completeTask(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("任务已完成，时间币已按权重分配", task));
    }
    
    @PostMapping("/{taskId}/members/{memberId}/weight")
    public ResponseEntity<ApiResponse<SkillFusionMember>> updateMemberWeight(
            @PathVariable Long taskId,
            @PathVariable Long memberId,
            @RequestParam Double newWeight,
            @AuthenticationPrincipal UserPrincipal principal) {
        SkillFusionMember member = skillFusionService.updateMemberWeight(taskId, memberId, newWeight, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("权重已更新", member));
    }
    
    @GetMapping("/{id}/members")
    public ResponseEntity<ApiResponse<List<SkillFusionMember>>> getTaskMembers(@PathVariable Long id) {
        List<SkillFusionMember> members = skillFusionService.getMembersByTask(id);
        return ResponseEntity.ok(ApiResponse.success(members));
    }
    
    @GetMapping("/my/published")
    public ResponseEntity<ApiResponse<List<SkillFusionTask>>> getMyPublishedTasks(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<SkillFusionTask> tasks = skillFusionService.getTasksByPublisher(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
    
    @GetMapping("/my/joined")
    public ResponseEntity<ApiResponse<List<SkillFusionMember>>> getMyJoinedTasks(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<SkillFusionMember> tasks = skillFusionService.getTasksByUser(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<SkillFusionTask>>> searchTasks(
            @RequestParam String keyword) {
        List<SkillFusionTask> tasks = skillFusionService.searchTasks(keyword);
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
    
    @PostMapping("/{taskId}/requirements")
    public ResponseEntity<ApiResponse<SkillRequirement>> addSkillRequirement(
            @PathVariable Long taskId,
            @RequestBody SkillRequirement requirement,
            @AuthenticationPrincipal UserPrincipal principal) {
        SkillRequirement createdRequirement = skillFusionService.addSkillRequirement(taskId, requirement, principal.getId());
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("技能需求添加成功", createdRequirement));
    }
    
    @DeleteMapping("/{taskId}/requirements/{requirementId}")
    public ResponseEntity<ApiResponse<Void>> removeSkillRequirement(
            @PathVariable Long taskId,
            @PathVariable Long requirementId,
            @AuthenticationPrincipal UserPrincipal principal) {
        skillFusionService.removeSkillRequirement(taskId, requirementId, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("技能需求已移除", null));
    }
    
    @GetMapping("/{taskId}/requirements")
    public ResponseEntity<ApiResponse<List<SkillRequirement>>> getSkillRequirements(
            @PathVariable Long taskId) {
        List<SkillRequirement> requirements = skillFusionService.getSkillRequirements(taskId);
        return ResponseEntity.ok(ApiResponse.success(requirements));
    }
}
