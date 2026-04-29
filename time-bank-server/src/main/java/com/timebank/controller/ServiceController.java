package com.timebank.controller;

import com.timebank.common.ApiResponse;
import com.timebank.dto.ServiceDTO;
import com.timebank.entity.Service;
import com.timebank.security.UserPrincipal;
import com.timebank.service.ServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/services")
public class ServiceController {
    
    @Autowired
    private ServiceService serviceService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<ServiceDTO>>> getRecentServices() {
        List<Service> services = serviceService.getRecentServices();
        List<ServiceDTO> dtos = services.stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(dtos));
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ServiceDTO>>> searchServices(@RequestParam String keyword) {
        List<Service> services = serviceService.searchServices(keyword);
        List<ServiceDTO> dtos = services.stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(dtos));
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<ServiceDTO>>> getServicesByCategory(@PathVariable String category) {
        List<Service> services = serviceService.getServicesByCategory(category);
        List<ServiceDTO> dtos = services.stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(dtos));
    }
    
    @GetMapping("/hot")
    public ResponseEntity<ApiResponse<List<ServiceDTO>>> getHotServices() {
        List<Service> services = serviceService.getHotServices();
        List<ServiceDTO> dtos = services.stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(dtos));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ServiceDTO>> getServiceById(@PathVariable Long id) {
        Service service = serviceService.findById(id);
        serviceService.incrementViewCount(id);
        return ResponseEntity.ok(ApiResponse.success(mapToDTO(service)));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<ServiceDTO>> createService(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody ServiceDTO serviceDTO) {
        Service service = serviceService.createService(serviceDTO, userPrincipal.getId());
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("发布成功", mapToDTO(service)));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ServiceDTO>> updateService(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id,
            @RequestBody ServiceDTO serviceDTO) {
        Service service = serviceService.updateService(id, serviceDTO, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success("更新成功", mapToDTO(service)));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteService(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        serviceService.deleteService(id, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }
    
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<ServiceDTO>>> getMyServices(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<Service> services = serviceService.getServicesByProvider(userPrincipal.getId());
        List<ServiceDTO> dtos = services.stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(dtos));
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<ServiceDTO>>> getServicesByUser(@PathVariable Long userId) {
        List<Service> services = serviceService.getServicesByProvider(userId);
        List<ServiceDTO> dtos = services.stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(dtos));
    }
    
    private ServiceDTO mapToDTO(Service service) {
        ServiceDTO dto = new ServiceDTO();
        dto.setId(service.getId());
        dto.setTitle(service.getTitle());
        dto.setDescription(service.getDescription());
        dto.setCategory(service.getCategory());
        dto.setTimePrice(service.getTimePrice());
        dto.setLocation(service.getLocation());
        dto.setContactInfo(service.getContactInfo());
        dto.setStatus(service.getStatus());
        dto.setProviderId(service.getProvider().getId());
        dto.setProviderName(service.getProvider().getNickname() != null ? 
            service.getProvider().getNickname() : service.getProvider().getUsername());
        return dto;
    }
}
