package com.timebank.service;

import com.timebank.entity.*;
import com.timebank.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ARTreasureHuntService {
    
    private final ARTreasureHuntRepository treasureHuntRepository;
    private final ARTreasureRepository treasureRepository;
    private final DonationRepository donationRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final UserRepository userRepository;
    private final TransactionService transactionService;
    
    @Value("${ar-treasure-hunt.treasure-radius:50}")
    private Integer treasureRadius;
    
    @Value("${ar-treasure-hunt.max-treasures-per-user:10}")
    private Integer maxTreasuresPerUser;
    
    @Value("${ar-treasure-hunt.time-reward-base:5}")
    private Double timeRewardBase;
    
    @Transactional(readOnly = true)
    public List<ARTreasureHunt> getActiveHuntsInCity(String city) {
        return treasureHuntRepository.findActiveHuntsInCity(city);
    }
    
    @Transactional(readOnly = true)
    public List<ARTreasureHunt> getActiveHuntsNearby(Double latitude, Double longitude, Double radiusKm) {
        double latRange = radiusKm / 110.574;
        double lngRange = radiusKm / (111.320 * Math.cos(Math.toRadians(latitude)));
        
        return treasureHuntRepository.findActiveHuntsInArea(
                latitude - latRange,
                latitude + latRange,
                longitude - lngRange,
                longitude + lngRange
        );
    }
    
    @Transactional(readOnly = true)
    public Optional<ARTreasureHunt> getHuntById(Long huntId) {
        return treasureHuntRepository.findById(huntId);
    }
    
    @Transactional
    public ARTreasureHunt createDonationHunt(
            Long userId,
            String city,
            Double centerLatitude,
            Double centerLongitude,
            String donationType,
            String itemName,
            String itemDescription,
            String itemImageUrl,
            Double pickupLatitude,
            Double pickupLongitude,
            String pickupAddress,
            Long beneficiaryId
    ) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        ARTreasureHunt hunt = new ARTreasureHunt();
        hunt.setName("爱心寻宝 - " + itemName);
        hunt.setDescription("通过AR寻宝游戏来捐赠闲置物品！找到所有宝藏后，捐赠者将获得时间币奖励。");
        hunt.setCity(city);
        hunt.setCenterLatitude(centerLatitude);
        hunt.setCenterLongitude(centerLongitude);
        hunt.setSearchRadiusMeters(500);
        hunt.setStatus(ARTreasureHunt.Status.DRAFT.name());
        hunt.setHuntType(ARTreasureHunt.HuntType.DONATION.name());
        hunt.setDonationType(donationType);
        hunt.setItemName(itemName);
        hunt.setItemDescription(itemDescription);
        hunt.setItemImageUrl(itemImageUrl);
        hunt.setPickupLatitude(pickupLatitude);
        hunt.setPickupLongitude(pickupLongitude);
        hunt.setPickupAddress(pickupAddress);
        hunt.setCreatedById(userId);
        hunt.setRewardPerTreasureBase(timeRewardBase);
        
        if (beneficiaryId != null) {
            beneficiaryRepository.findById(beneficiaryId).ifPresent(beneficiary -> {
                hunt.setBeneficiaryId(beneficiaryId);
                hunt.setBeneficiaryName(beneficiary.getName());
            });
        }
        
        hunt = treasureHuntRepository.save(hunt);
        
        generateTreasuresForHunt(hunt);
        
        return hunt;
    }
    
    @Transactional
    public ARTreasureHunt activateHunt(Long huntId) {
        ARTreasureHunt hunt = treasureHuntRepository.findById(huntId)
                .orElseThrow(() -> new RuntimeException("Hunt not found"));
        
        hunt.setStatus(ARTreasureHunt.Status.ACTIVE.name());
        hunt.setStartTime(java.time.LocalDateTime.now());
        
        return treasureHuntRepository.save(hunt);
    }
    
    @Transactional
    public ARTreasureHunt pauseHunt(Long huntId) {
        ARTreasureHunt hunt = treasureHuntRepository.findById(huntId)
                .orElseThrow(() -> new RuntimeException("Hunt not found"));
        
        hunt.setStatus(ARTreasureHunt.Status.PAUSED.name());
        
        return treasureHuntRepository.save(hunt);
    }
    
    @Transactional
    public ARTreasureHunt completeHunt(Long huntId) {
        ARTreasureHunt hunt = treasureHuntRepository.findById(huntId)
                .orElseThrow(() -> new RuntimeException("Hunt not found"));
        
        hunt.setStatus(ARTreasureHunt.Status.COMPLETED.name());
        hunt.setEndTime(java.time.LocalDateTime.now());
        
        return treasureHuntRepository.save(hunt);
    }
    
    @Transactional(readOnly = true)
    public List<ARTreasure> getVisibleTreasures(Long huntId) {
        return treasureRepository.findVisibleTreasuresInHunt(huntId);
    }
    
    @Transactional(readOnly = true)
    public List<ARTreasure> getTreasuresNearby(Long huntId, Double latitude, Double longitude, Double radiusMeters) {
        double latRange = radiusMeters / 110574.0;
        double lngRange = radiusMeters / (111320.0 * Math.cos(Math.toRadians(latitude)));
        
        return treasureRepository.findNearbyTreasures(
                huntId,
                latitude - latRange,
                latitude + latRange,
                longitude - lngRange,
                longitude + lngRange
        );
    }
    
    @Transactional
    public Map<String, Object> discoverTreasure(
            Long treasureId,
            Long userId,
            Double userLatitude,
            Double userLongitude
    ) {
        ARTreasure treasure = treasureRepository.findById(treasureId)
                .orElseThrow(() -> new RuntimeException("Treasure not found"));
        
        if (treasure.getIsFound()) {
            throw new RuntimeException("Treasure already found");
        }
        
        double distance = calculateDistance(
                treasure.getLatitude(), treasure.getLongitude(),
                userLatitude, userLongitude
        );
        
        if (distance > treasure.getDiscoveryRadiusMeters()) {
            Map<String, Object> result = new HashMap<>();
            result.put("found", false);
            result.put("distance", distance);
            result.put("requiredDistance", treasure.getDiscoveryRadiusMeters());
            result.put("hint", getHint(treasure, distance));
            return result;
        }
        
        treasure.setIsFound(true);
        treasure.setFoundById(userId);
        treasure.setFoundAt(java.time.LocalDateTime.now());
        treasure.setFoundDistanceMeters(distance);
        treasure = treasureRepository.save(treasure);
        
        ARTreasureHunt hunt = treasure.getTreasureHunt();
        hunt.setTreasuresFoundCount(hunt.getTreasuresFoundCount() + 1);
        hunt.setTotalRewardsDistributed(hunt.getTotalRewardsDistributed() + treasure.getRewardAmount());
        treasureHuntRepository.save(hunt);
        
        User user = userRepository.getReferenceById(userId);
        
        double rewardAmount = calculateReward(treasure);
        
        transactionService.recordTransaction(
                user,
                null,
                "AR_TREASURE_REWARD",
                rewardAmount,
                "AR寻宝奖励: " + treasure.getName() + " (稀有度: " + treasure.getRarity() + ")"
        );
        
        Map<String, Object> result = new HashMap<>();
        result.put("found", true);
        result.put("treasureId", treasure.getId());
        result.put("treasureName", treasure.getName());
        result.put("treasureType", treasure.getTreasureType());
        result.put("rarity", treasure.getRarity());
        result.put("rewardAmount", rewardAmount);
        result.put("storyText", treasure.getStoryText());
        result.put("totalFound", hunt.getTreasuresFoundCount());
        result.put("totalTreasures", treasureRepository.countTotalTreasuresInHunt(hunt.getId()));
        
        return result;
    }
    
    @Transactional
    public ARTreasure revealNextTreasure(Long huntId, Integer currentOrder) {
        List<ARTreasure> treasures = treasureRepository.findByTreasureHuntIdOrderByHuntOrderAsc(huntId);
        
        for (ARTreasure treasure : treasures) {
            if (treasure.getHuntOrder() > currentOrder && !treasure.getIsHidden()) {
                return treasure;
            }
        }
        
        int nextOrder = currentOrder + 1;
        for (ARTreasure treasure : treasures) {
            if (treasure.getHuntOrder() == nextOrder && treasure.getIsHidden()) {
                treasure.setIsHidden(false);
                return treasureRepository.save(treasure);
            }
        }
        
        return null;
    }
    
    private void generateTreasuresForHunt(ARTreasureHunt hunt) {
        List<ARTreasure.TreasureType> types = Arrays.asList(
                ARTreasure.TreasureType.DONATION_BOX,
                ARTreasure.TreasureType.SERVICE_TOKEN,
                ARTreasure.TreasureType.GOLDEN_HEART,
                ARTreasure.TreasureType.MAGIC_KEY,
                ARTreasure.TreasureType.STAR_FRAGMENT,
                ARTreasure.TreasureType.RAINBOW_CRYSTAL
        );
        
        List<ARTreasure.Rarity> rarities = Arrays.asList(
                ARTreasure.Rarity.COMMON,
                ARTreasure.Rarity.COMMON,
                ARTreasure.Rarity.COMMON,
                ARTreasure.Rarity.UNCOMMON,
                ARTreasure.Rarity.UNCOMMON,
                ARTreasure.Rarity.RARE
        );
        
        Random random = new Random();
        
        int treasureCount = 5 + random.nextInt(4);
        
        for (int i = 0; i < treasureCount; i++) {
            ARTreasure treasure = new ARTreasure();
            treasure.setTreasureHunt(hunt);
            treasure.setTreasureType(types.get(random.nextInt(types.size())).name());
            treasure.setRarity(rarities.get(i % rarities.size()).name());
            
            ARTreasure.Rarity rarity = ARTreasure.Rarity.valueOf(treasure.getRarity());
            treasure.setRewardAmount(rarity.getBaseReward());
            
            treasure.setName(generateTreasureName(treasure.getTreasureType(), i + 1));
            treasure.setDescription("第 " + (i + 1) + " 个宝藏");
            
            treasure.setLatitude(hunt.getCenterLatitude() + (random.nextDouble() - 0.5) * 0.01);
            treasure.setLongitude(hunt.getCenterLongitude() + (random.nextDouble() - 0.5) * 0.01);
            
            treasure.setDiscoveryRadiusMeters(treasureRadius);
            treasure.setHuntOrder(i + 1);
            treasure.setIsHidden(i > 0);
            treasure.setIsFound(false);
            
            treasure.setHintText(generateHint(i + 1, treasureCount));
            treasure.setStoryText(generateStory(treasure.getTreasureType(), i + 1, hunt.getItemName()));
            
            treasureRepository.save(treasure);
        }
    }
    
    private String generateTreasureName(String type, int index) {
        Map<String, String[]> names = new HashMap<>();
        names.put("DONATION_BOX", new String[]{"爱心宝箱", "希望之盒", "分享礼盒"});
        names.put("SERVICE_TOKEN", new String[]{"服务令牌", "帮助凭证", "互助勋章"});
        names.put("GOLDEN_HEART", new String[]{"金色爱心", "温暖之心", "感恩之心"});
        names.put("MAGIC_KEY", new String[]{"魔法钥匙", "分享密钥", "互助之钥"});
        names.put("STAR_FRAGMENT", new String[]{"星星碎片", "星光点点", "星愿碎片"});
        names.put("RAINBOW_CRYSTAL", new String[]{"彩虹水晶", "七彩宝石", "希望之晶"});
        
        String[] typeNames = names.getOrDefault(type, new String[]{"神秘宝藏"});
        return typeNames[Math.min(index - 1, typeNames.length - 1)];
    }
    
    private String generateHint(int current, int total) {
        List<String> hints = Arrays.asList(
                "这个宝藏就在附近，仔细观察周围的环境...",
                "继续探索，下一个宝藏离你不远了！",
                "爱心就在你身边，用心感受...",
                "分享的快乐就在前方，继续寻找吧！",
                "温暖的光芒正在指引你...",
                "互助的力量会帮助你找到方向..."
        );
        return hints.get((current - 1) % hints.size());
    }
    
    private String generateStory(String type, int order, String itemName) {
        Map<String, String> stories = new HashMap<>();
        stories.put("DONATION_BOX", "你找到了一个爱心宝箱！里面装满了对" + itemName + "的美好祝愿。每一份闲置物品都是一份爱心的传递。");
        stories.put("SERVICE_TOKEN", "一枚闪亮的服务令牌！它代表着帮助他人的承诺。持有这枚令牌，你可以用时间兑换他人的帮助。");
        stories.put("GOLDEN_HEART", "一颗温暖的金色爱心！它象征着捐赠者的善意。当你找到这颗心，意味着你距离完成这份爱心捐赠更近了一步。");
        stories.put("MAGIC_KEY", "一把神奇的钥匙！它能打开互助之门。用这把钥匙，你可以开启更多的爱心传递机会。");
        stories.put("STAR_FRAGMENT", "一片闪闪发光的星星碎片！它来自天空，代表着每一份微小但珍贵的善意。");
        stories.put("RAINBOW_CRYSTAL", "一颗绚丽的彩虹水晶！它折射出七种颜色，象征着社区互助的多样性和美好。");
        
        return stories.getOrDefault(type, "你找到了一份珍贵的宝藏！");
    }
    
    private double calculateDistance(Double lat1, Double lon1, Double lat2, Double lon2) {
        final int R = 6371;
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c * 1000;
    }
    
    private String getHint(ARTreasure treasure, double distance) {
        if (distance < 100) {
            return "你离宝藏非常近了！仔细观察周围的环境。";
        } else if (distance < 200) {
            return "宝藏就在附近，继续探索这个方向！";
        } else if (distance < 500) {
            return "你正在接近宝藏，保持这个方向继续前进。";
        } else {
            return "宝藏可能在另一个方向，试试换个方向探索。";
        }
    }
    
    private double calculateReward(ARTreasure treasure) {
        ARTreasure.Rarity rarity = ARTreasure.Rarity.valueOf(treasure.getRarity());
        double baseReward = rarity.getBaseReward();
        double multiplier = rarity.getRewardMultiplier();
        
        return baseReward * multiplier;
    }
    
    @Transactional(readOnly = true)
    public List<ARTreasure> getFoundTreasuresByUser(Long userId) {
        return treasureRepository.findByFoundByIdOrderByFoundAtDesc(userId);
    }
    
    @Transactional(readOnly = true)
    public List<ARTreasureHunt> getHuntsByCreator(Long userId) {
        return treasureHuntRepository.findByCreatedByIdOrderByCreatedAtDesc(userId);
    }
}
