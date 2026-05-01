package com.timebank.controller;

import com.timebank.common.ApiResponse;
import com.timebank.entity.FutureTask;
import com.timebank.security.UserPrincipal;
import com.timebank.service.FutureTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/future-tasks")
public class FutureTaskController {
    
    @Autowired
    private FutureTaskService futureTaskService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<FutureTask>>> getOpenTasks() {
        List<FutureTask> tasks = futureTaskService.getOpenTasks();
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FutureTask>> getTaskById(@PathVariable Long id) {
        FutureTask task = futureTaskService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(task));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<FutureTask>> createTask(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody FutureTask task) {
        FutureTask createdTask = futureTaskService.createTask(task, principal.getId());
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("任务发布成功", createdTask));
    }
    
    @PostMapping("/{id}/accept")
    public ResponseEntity<ApiResponse<FutureTask>> acceptTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        FutureTask task = futureTaskService.acceptTask(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("抢单成功", task));
    }
    
    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<FutureTask>> completeTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        FutureTask task = futureTaskService.completeTask(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("任务完成，时间币已转账", task));
    }
    
    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<FutureTask>> cancelTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        FutureTask task = futureTaskService.cancelTask(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("任务已取消", task));
    }
    
    @PostMapping("/{id}/increase-reward")
    public ResponseEntity<ApiResponse<FutureTask>> increaseReward(
            @PathVariable Long id,
            @RequestParam Double extraAmount,
            @AuthenticationPrincipal UserPrincipal principal) {
        FutureTask task = futureTaskService.increaseReward(id, extraAmount, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("追加悬赏成功", task));
    }
    
    @GetMapping("/my/published")
    public ResponseEntity<ApiResponse<List<FutureTask>>> getMyPublishedTasks(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<FutureTask> tasks = futureTaskService.getTasksByPublisher(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
    
    @GetMapping("/my/accepted")
    public ResponseEntity<ApiResponse<List<FutureTask>>> getMyAcceptedTasks(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<FutureTask> tasks = futureTaskService.getTasksByAcceptedUser(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<FutureTask>>> searchTasks(
            @RequestParam String keyword) {
        List<FutureTask> tasks = futureTaskService.searchTasks(keyword);
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<FutureTask>>> getTasksByCategory(
            @PathVariable String category) {
        List<FutureTask> tasks = futureTaskService.getTasksByCategory(category);
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
    
    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<List<FutureTask>>> getUpcomingTasks(
            @RequestParam(defaultValue = "7") int days) {
        List<FutureTask> tasks = futureTaskService.getUpcomingTasks(days);
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
}
