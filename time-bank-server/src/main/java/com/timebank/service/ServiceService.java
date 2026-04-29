package com.timebank.service;

import com.timebank.dto.ServiceDTO;
import com.timebank.entity.Service;
import com.timebank.entity.User;
import com.timebank.exception.ResourceNotFoundException;
import com.timebank.repository.ServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServiceService {
    
    @Autowired
    private ServiceRepository serviceRepository;
    
    @Autowired
    private UserService userService;
    
    public Service findById(Long id) {
        return serviceRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("服务不存在，ID: " + id));
    }
    
    @Transactional
    public Service createService(ServiceDTO serviceDTO, Long providerId) {
        User provider = userService.findById(providerId);
        
        Service service = new Service();
        service.setTitle(serviceDTO.getTitle());
        service.setDescription(serviceDTO.getDescription());
        service.setCategory(serviceDTO.getCategory());
        service.setTimePrice(serviceDTO.getTimePrice());
        service.setLocation(serviceDTO.getLocation());
        service.setContactInfo(serviceDTO.getContactInfo());
        service.setProvider(provider);
        service.setStatus("available");
        service.setViewCount(0);
        
        return serviceRepository.save(service);
    }
    
    @Transactional
    public Service updateService(Long serviceId, ServiceDTO serviceDTO, Long userId) {
        Service service = findById(serviceId);
        
        if (!service.getProvider().getId().equals(userId)) {
            throw new RuntimeException("无权修改此服务");
        }
        if (!"available".equals(service.getStatus())) {
            throw new RuntimeException("服务已不可编辑");
        }
        
        if (serviceDTO.getTitle() != null) {
            service.setTitle(serviceDTO.getTitle());
        }
        if (serviceDTO.getDescription() != null) {
            service.setDescription(serviceDTO.getDescription());
        }
        if (serviceDTO.getCategory() != null) {
            service.setCategory(serviceDTO.getCategory());
        }
        if (serviceDTO.getTimePrice() != null) {
            service.setTimePrice(serviceDTO.getTimePrice());
        }
        if (serviceDTO.getLocation() != null) {
            service.setLocation(serviceDTO.getLocation());
        }
        if (serviceDTO.getContactInfo() != null) {
            service.setContactInfo(serviceDTO.getContactInfo());
        }
        
        return serviceRepository.save(service);
    }
    
    @Transactional
    public Service deleteService(Long serviceId, Long userId) {
        Service service = findById(serviceId);
        
        if (!service.getProvider().getId().equals(userId)) {
            throw new RuntimeException("无权删除此服务");
        }
        
        service.setStatus("deleted");
        return serviceRepository.save(service);
    }
    
    @Transactional
    public void incrementViewCount(Long serviceId) {
        Service service = findById(serviceId);
        service.setViewCount(service.getViewCount() + 1);
        serviceRepository.save(service);
    }
    
    @Cacheable(value = "recentServices")
    public List<Service> getRecentServices() {
        return serviceRepository.findRecentServices();
    }
    
    public List<Service> getServicesByCategory(String category) {
        return serviceRepository.findByCategoryAndStatusOrderByCreatedAtDesc(category, "available");
    }
    
    public List<Service> getServicesByProvider(Long providerId) {
        User provider = userService.findById(providerId);
        return serviceRepository.findByProvider(provider);
    }
    
    public List<Service> searchServices(String keyword) {
        return serviceRepository.searchServices(keyword);
    }
    
    @Cacheable(value = "hotServices")
    public List<Service> getHotServices() {
        return serviceRepository.findByStatusOrderByViewCountDesc("available");
    }
}
