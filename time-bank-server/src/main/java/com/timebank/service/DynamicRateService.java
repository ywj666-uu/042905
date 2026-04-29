package com.timebank.service;

import com.timebank.entity.DynamicRate;
import com.timebank.entity.RateLog;
import com.timebank.repository.DynamicRateRepository;
import com.timebank.repository.RateLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

@Service
public class DynamicRateService {
    
    private static final Logger logger = LoggerFactory.getLogger(DynamicRateService.class);
    
    @Autowired
    private DynamicRateRepository dynamicRateRepository;
    
    @Autowired
    private RateLogRepository rateLogRepository;
    
    private static final double BASE_RATE = 1.0;
    private static final double MIN_RATE = 0.5;
    private static final double MAX_RATE = 3.0;
    
    public DynamicRate findById(Long id) {
        return dynamicRateRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("动态汇率不存在"));
    }
    
    @Transactional
    public DynamicRate createRate(DynamicRate rate) {
        if (rate.getBaseRate() == null) {
            rate.setBaseRate(BASE_RATE);
        }
        if (rate.getCurrentRate() == null) {
            rate.setCurrentRate(rate.getBaseRate());
        }
        if (rate.getMinRate() == null) {
            rate.setMinRate(MIN_RATE);
        }
        if (rate.getMaxRate() == null) {
            rate.setMaxRate(MAX_RATE);
        }
        if (rate.getActive() == null) {
            rate.setActive(true);
        }
        if (rate.getPriority() == null) {
            rate.setPriority(0);
        }
        
        return dynamicRateRepository.save(rate);
    }
    
    @Transactional
    public DynamicRate updateRate(Long id, DynamicRate rateUpdate) {
        DynamicRate rate = findById(id);
        
        if (rateUpdate.getBaseRate() != null) {
            rate.setBaseRate(rateUpdate.getBaseRate());
        }
        if (rateUpdate.getCurrentRate() != null) {
            rate.setCurrentRate(rateUpdate.getCurrentRate());
        }
        if (rateUpdate.getMinRate() != null) {
            rate.setMinRate(rateUpdate.getMinRate());
        }
        if (rateUpdate.getMaxRate() != null) {
            rate.setMaxRate(rateUpdate.getMaxRate());
        }
        if (rateUpdate.getCategory() != null) {
            rate.setCategory(rateUpdate.getCategory());
        }
        if (rateUpdate.getRateType() != null) {
            rate.setRateType(rateUpdate.getRateType());
        }
        if (rateUpdate.getDayOfWeek() != null) {
            rate.setDayOfWeek(rateUpdate.getDayOfWeek());
        }
        if (rateUpdate.getStartHour() != null) {
            rate.setStartHour(rateUpdate.getStartHour());
        }
        if (rateUpdate.getEndHour() != null) {
            rate.setEndHour(rateUpdate.getEndHour());
        }
        if (rateUpdate.getActive() != null) {
            rate.setActive(rateUpdate.getActive());
        }
        if (rateUpdate.getPriority() != null) {
            rate.setPriority(rateUpdate.getPriority());
        }
        if (rateUpdate.getDescription() != null) {
            rate.setDescription(rateUpdate.getDescription());
        }
        
        return dynamicRateRepository.save(rate);
    }
    
    @Transactional
    public void deleteRate(Long id) {
        dynamicRateRepository.deleteById(id);
    }
    
    public List<DynamicRate> getAllActiveRates() {
        return dynamicRateRepository.findByActiveTrueOrderByPriorityDesc();
    }
    
    public List<DynamicRate> getRatesByCategory(String category) {
        return dynamicRateRepository.findByCategoryAndActiveTrueOrderByPriorityDesc(category);
    }
    
    public double calculateCurrentRate(String category) {
        LocalDateTime now = LocalDateTime.now();
        DayOfWeek dayOfWeek = now.getDayOfWeek();
        int hour = now.getHour();
        
        List<DynamicRate> rates = dynamicRateRepository.findApplicableRates(category);
        
        for (DynamicRate rate : rates) {
            if (matchesTimeCondition(rate, dayOfWeek, hour)) {
                return rate.getCurrentRate();
            }
        }
        
        return BASE_RATE;
    }
    
    private boolean matchesTimeCondition(DynamicRate rate, DayOfWeek dayOfWeek, int hour) {
        if (rate.getDayOfWeek() != null && rate.getDayOfWeek() != dayOfWeek) {
            return false;
        }
        
        if (rate.getStartHour() != null && rate.getEndHour() != null) {
            if (hour < rate.getStartHour() || hour >= rate.getEndHour()) {
                return false;
            }
        }
        
        return true;
    }
    
    @Transactional
    @Scheduled(cron = "0 0 * * * ?")
    public void updateRatesBySchedule() {
        logger.info("执行定时汇率更新任务");
        
        LocalDateTime now = LocalDateTime.now();
        DayOfWeek dayOfWeek = now.getDayOfWeek();
        int hour = now.getHour();
        
        List<DynamicRate> allRates = dynamicRateRepository.findByActiveTrueOrderByPriorityDesc();
        
        for (DynamicRate rate : allRates) {
            if (shouldUpdateRate(rate, dayOfWeek, hour)) {
                double oldRate = rate.getCurrentRate();
                double newRate = calculateNewRate(rate, dayOfWeek, hour);
                
                if (Math.abs(oldRate - newRate) > 0.01) {
                    rate.setCurrentRate(newRate);
                    dynamicRateRepository.save(rate);
                    
                    logRateChange(rate, oldRate, newRate, "schedule");
                    
                    logger.info("汇率更新: 分类={}, 旧汇率={}, 新汇率={}", 
                        rate.getCategory(), oldRate, newRate);
                }
            }
        }
    }
    
    private boolean shouldUpdateRate(DynamicRate rate, DayOfWeek dayOfWeek, int hour) {
        return rate.getConditionType() != null && (
            "time".equals(rate.getConditionType()) ||
            "day".equals(rate.getConditionType())
        );
    }
    
    private double calculateNewRate(DynamicRate rate, DayOfWeek dayOfWeek, int hour) {
        double baseRate = rate.getBaseRate();
        double minRate = rate.getMinRate();
        double maxRate = rate.getMaxRate();
        
        if ("time".equals(rate.getConditionType())) {
            if (rate.getStartHour() != null && rate.getEndHour() != null) {
                if (hour >= rate.getStartHour() && hour < rate.getEndHour()) {
                    return Math.min(maxRate, baseRate * 1.5);
                }
            }
        }
        
        if ("day".equals(rate.getConditionType()) && rate.getDayOfWeek() != null) {
            if (dayOfWeek == rate.getDayOfWeek()) {
                return Math.min(maxRate, baseRate * 1.3);
            }
        }
        
        return Math.max(minRate, baseRate);
    }
    
    @Transactional
    public double adjustRateByDemand(String category, int supplyCount, int demandCount) {
        List<DynamicRate> rates = dynamicRateRepository.findApplicableRates(category);
        
        for (DynamicRate rate : rates) {
            if ("demand".equals(rate.getConditionType())) {
                double oldRate = rate.getCurrentRate();
                double baseRate = rate.getBaseRate();
                double minRate = rate.getMinRate();
                double maxRate = rate.getMaxRate();
                
                double supplyDemandRatio = (double) supplyCount / Math.max(1, demandCount);
                double newRate;
                
                if (supplyDemandRatio < 0.5) {
                    newRate = Math.min(maxRate, baseRate * 2.0);
                } else if (supplyDemandRatio < 1.0) {
                    newRate = Math.min(maxRate, baseRate * 1.5);
                } else if (supplyDemandRatio > 3.0) {
                    newRate = Math.max(minRate, baseRate * 0.7);
                } else {
                    newRate = Math.max(minRate, baseRate);
                }
                
                if (Math.abs(oldRate - newRate) > 0.01) {
                    rate.setCurrentRate(newRate);
                    dynamicRateRepository.save(rate);
                    
                    RateLog log = new RateLog();
                    log.setDynamicRate(rate);
                    log.setCategory(category);
                    log.setRateType(rate.getRateType());
                    log.setOldRate(oldRate);
                    log.setNewRate(newRate);
                    log.setReason("供需关系调整");
                    log.setTriggerType("demand");
                    log.setSupplyCount(supplyCount);
                    log.setDemandCount(demandCount);
                    rateLogRepository.save(log);
                    
                    return newRate;
                }
            }
        }
        
        return BASE_RATE;
    }
    
    @Transactional
    public double adjustRateByWeather(String category, String weatherCondition) {
        List<DynamicRate> rates = dynamicRateRepository.findWeatherRelatedRates();
        
        for (DynamicRate rate : rates) {
            if (rate.getConditionType() != null && rate.getConditionType().equals("weather")) {
                String conditionValue = rate.getConditionValue();
                if (conditionValue != null && conditionValue.equals(weatherCondition)) {
                    double oldRate = rate.getCurrentRate();
                    double newRate = Math.min(rate.getMaxRate(), rate.getBaseRate() * 2.0);
                    
                    if (Math.abs(oldRate - newRate) > 0.01) {
                        rate.setCurrentRate(newRate);
                        dynamicRateRepository.save(rate);
                        
                        logRateChange(rate, oldRate, newRate, "weather");
                        
                        return newRate;
                    }
                }
            }
        }
        
        return BASE_RATE;
    }
    
    private void logRateChange(DynamicRate rate, double oldRate, double newRate, String triggerType) {
        RateLog log = new RateLog();
        log.setDynamicRate(rate);
        log.setCategory(rate.getCategory());
        log.setRateType(rate.getRateType());
        log.setOldRate(oldRate);
        log.setNewRate(newRate);
        log.setReason("定时任务调整");
        log.setTriggerType(triggerType);
        rateLogRepository.save(log);
    }
    
    public List<RateLog> getRecentRateLogs(int limit) {
        return rateLogRepository.findLatestLogs(limit);
    }
    
    public List<RateLog> getRateLogsByCategory(String category, int hours) {
        LocalDateTime startTime = LocalDateTime.now().minusHours(hours);
        return rateLogRepository.findRecentLogsByCategory(category, startTime);
    }
}
