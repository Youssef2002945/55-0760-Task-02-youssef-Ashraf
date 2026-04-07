package com.example.lab05.dto;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import com.example.lab05.model.cassandra.SensorReading;
import com.example.lab05.model.mongo.PurchaseReceipt;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class DashboardResponse implements Serializable {

    private String personName;
    private Double totalSpent;
    private Integer purchaseCount;
    private List<PurchaseReceipt> recentPurchases;
    private List<Map<String, Object>> friendRecommendations;
    private List<String> friendsOfFriends;
    private List<SensorReading> recentActivity;
    private List<String> youMightAlsoLike;
    private boolean servedFromCache;

    @JsonCreator
    public DashboardResponse(
            @JsonProperty("personName") String personName,
            @JsonProperty("totalSpent") Double totalSpent,
            @JsonProperty("purchaseCount") Integer purchaseCount,
            @JsonProperty("recentPurchases") List<PurchaseReceipt> recentPurchases,
            @JsonProperty("friendRecommendations") List<Map<String, Object>> friendRecommendations,
            @JsonProperty("friendsOfFriends") List<String> friendsOfFriends,
            @JsonProperty("recentActivity") List<SensorReading> recentActivity,
            @JsonProperty("youMightAlsoLike") List<String> youMightAlsoLike,
            @JsonProperty("servedFromCache") boolean servedFromCache) {
        this.personName = personName;
        this.totalSpent = totalSpent;
        this.purchaseCount = purchaseCount;
        this.recentPurchases = recentPurchases;
        this.friendRecommendations = friendRecommendations;
        this.friendsOfFriends = friendsOfFriends;
        this.recentActivity = recentActivity;
        this.youMightAlsoLike = youMightAlsoLike;
        this.servedFromCache = servedFromCache;
    }

    // Default constructor for Jackson
    public DashboardResponse() {}

    public String getPersonName() { return personName; }
    public void setPersonName(String personName) { this.personName = personName; }

    public Double getTotalSpent() { return totalSpent; }
    public void setTotalSpent(Double totalSpent) { this.totalSpent = totalSpent; }

    public Integer getPurchaseCount() { return purchaseCount; }
    public void setPurchaseCount(Integer purchaseCount) { this.purchaseCount = purchaseCount; }

    public List<PurchaseReceipt> getRecentPurchases() { return recentPurchases; }
    public void setRecentPurchases(List<PurchaseReceipt> recentPurchases) { this.recentPurchases = recentPurchases; }

    public List<Map<String, Object>> getFriendRecommendations() { return friendRecommendations; }
    public void setFriendRecommendations(List<Map<String, Object>> friendRecommendations) { this.friendRecommendations = friendRecommendations; }

    public List<String> getFriendsOfFriends() { return friendsOfFriends; }
    public void setFriendsOfFriends(List<String> friendsOfFriends) { this.friendsOfFriends = friendsOfFriends; }

    public List<SensorReading> getRecentActivity() { return recentActivity; }
    public void setRecentActivity(List<SensorReading> recentActivity) { this.recentActivity = recentActivity; }

    public List<String> getYouMightAlsoLike() { return youMightAlsoLike; }
    public void setYouMightAlsoLike(List<String> youMightAlsoLike) { this.youMightAlsoLike = youMightAlsoLike; }

    public boolean isServedFromCache() { return servedFromCache; }
    public void setServedFromCache(boolean servedFromCache) { this.servedFromCache = servedFromCache; }
}