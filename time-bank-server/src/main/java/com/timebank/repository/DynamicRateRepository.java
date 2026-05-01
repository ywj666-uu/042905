package com.timebank.repository;

import com.timebank.entity.DynamicRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

@Repository
public interface DynamicRateRepository extends JpaRepository<DynamicRate, Long> {
    
    List<DynamicRate> findByActiveTrueOrderByPriorityDesc();
    
    List<DynamicRate> findByCategoryAndActiveTrueOrderByPriorityDesc(String category);
    
    @Query("SELECT d FROM DynamicRate d WHERE d.active = true AND (d.category = :category OR d.category = 'all') ORDER BY d.priority DESC")
    List<DynamicRate> findApplicableRates(String category);
    
    @Query("SELECT d FROM DynamicRate d WHERE d.active = true AND d.rateType = :rateType ORDER BY d.priority DESC")
    List<DynamicRate> findByRateTypeAndActiveTrue(String rateType);
    
    @Query("SELECT d FROM DynamicRate d WHERE d.active = true AND d.dayOfWeek = :dayOfWeek ORDER BY d.priority DESC")
    List<DynamicRate> findByDayOfWeekAndActiveTrue(DayOfWeek dayOfWeek);
    
    @Query("SELECT d FROM DynamicRate d WHERE d.active = true AND d.category = :category AND d.dayOfWeek = :dayOfWeek ORDER BY d.priority DESC")
    Optional<DynamicRate> findByCategoryAndDayOfWeek(String category, DayOfWeek dayOfWeek);
    
    @Query("SELECT DISTINCT d.category FROM DynamicRate d WHERE d.active = true")
    List<String> findAllActiveCategories();
    
    @Query("SELECT d FROM DynamicRate d WHERE d.active = true AND d.conditionType = 'weather' ORDER BY d.priority DESC")
    List<DynamicRate> findWeatherRelatedRates();
    
    @Query("SELECT d FROM DynamicRate d WHERE d.active = true AND d.conditionType = 'time' ORDER BY d.priority DESC")
    List<DynamicRate> findTimeRelatedRates();
    
    @Query("SELECT d FROM DynamicRate d WHERE d.active = true AND d.conditionType = 'demand' ORDER BY d.priority DESC")
    List<DynamicRate> findDemandRelatedRates();
}
