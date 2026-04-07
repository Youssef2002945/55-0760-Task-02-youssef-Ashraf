package com.example.lab05.service;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.example.lab05.dto.DashboardResponse;
import com.example.lab05.model.cassandra.SensorReading;
import com.example.lab05.model.elastic.ProductDocument;
import com.example.lab05.model.mongo.PurchaseReceipt;
import com.example.lab05.repository.mongo.PurchaseReceiptRepository;

@Service
public class DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardService.class);

    private final PurchaseReceiptRepository purchaseReceiptRepository;
    private final SocialGraphService socialGraphService;
    private final SensorService sensorService;
    private final ProductSearchService searchService;
    private final RedisTemplate<String, Object> redisTemplate;

    public DashboardService(PurchaseReceiptRepository purchaseReceiptRepository,
                            SocialGraphService socialGraphService,
                            SensorService sensorService,
                            ProductSearchService searchService,
                            RedisTemplate<String, Object> redisTemplate) {
        this.purchaseReceiptRepository = purchaseReceiptRepository;
        this.socialGraphService = socialGraphService;
        this.sensorService = sensorService;
        this.searchService = searchService;
        this.redisTemplate = redisTemplate;
    }

    public DashboardResponse getDashboard(String personName) {

        // Step 0 — Redis (check cache)
        String cacheKey = "dashboard:" + personName;
        try {
            Object cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached instanceof DashboardResponse dr) {
                dr.setServedFromCache(true);
                return dr;
            } else if (cached != null) {
                log.warn("Cache hit but wrong type: {}", cached.getClass().getName());
            }
        } catch (Exception e) {
            log.warn("Redis cache check failed for {}: {}", personName, e.getMessage());
            e.printStackTrace();
        }

        // Step 1 — MongoDB
        List<PurchaseReceipt> allReceipts = purchaseReceiptRepository.findByPersonName(personName);
        double totalSpent = allReceipts.stream()
                .mapToDouble(PurchaseReceipt::getTotalPrice).sum();
        int purchaseCount = allReceipts.size();
        List<PurchaseReceipt> recentPurchases = allReceipts.stream()
                .skip(Math.max(0, allReceipts.size() - 5))
                .collect(Collectors.toList());

        // Step 2 — Neo4j (soft)
        List<Map<String, Object>> friendRecommendations = Collections.emptyList();
        List<String> friendsOfFriends = Collections.emptyList();
        try {
            friendRecommendations = socialGraphService.getRecommendations(personName, 5);
            friendsOfFriends = socialGraphService.getFriendsOfFriends(personName)
                    .stream()
                    .map(p -> p.getName())
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("Failed to fetch Neo4j data for {}: {}", personName, e.getMessage());
        }

        // Step 3 — Cassandra (soft)
        List<SensorReading> recentActivity = Collections.emptyList();
        try {
            recentActivity = sensorService.getLatestReadings(
                    "user-activity-" + personName.toLowerCase(), 10);
        } catch (Exception e) {
            log.warn("Failed to fetch activity for {}: {}", personName, e.getMessage());
        }

        // Step 4 — Elasticsearch (soft)
        List<String> youMightAlsoLike = Collections.emptyList();
        try {
            Set<String> alreadyBought = allReceipts.stream()
                    .map(PurchaseReceipt::getProductName)
                    .collect(Collectors.toSet());
            List<String> categories = allReceipts.stream()
                    .map(PurchaseReceipt::getProductCategory)
                    .distinct()
                    .collect(Collectors.toList());

            youMightAlsoLike = categories.stream()
                    .flatMap(category -> searchService.getByCategory(category).stream()
                            .map(ProductDocument::getName)
                            .filter(name -> !alreadyBought.contains(name))
                            .limit(2))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("Failed to fetch ES suggestions for {}: {}", personName, e.getMessage());
        }

        // Step 5 — Construct and cache
        DashboardResponse response = new DashboardResponse(
                personName, totalSpent, purchaseCount,
                recentPurchases, friendRecommendations,
                friendsOfFriends, recentActivity,
                youMightAlsoLike, false
        );

        try {
            redisTemplate.opsForValue().set(cacheKey, response, Duration.ofMinutes(5));
        } catch (Exception e) {
            log.warn("Failed to cache dashboard for {}: {}", personName, e.getMessage());
        }

        return response;
    }
}