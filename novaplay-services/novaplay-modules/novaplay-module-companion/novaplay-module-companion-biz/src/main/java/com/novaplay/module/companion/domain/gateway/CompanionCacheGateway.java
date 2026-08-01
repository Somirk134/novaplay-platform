package com.novaplay.module.companion.domain.gateway;

public interface CompanionCacheGateway {
    void evictProfile(Long companionId);
    void evictGame(Long companionId);
    void evictPrice(Long serviceId);
    void evictSchedule(Long companionId);
    void evictOnline(Long companionId);
    void evictAccept(Long companionId);
    void evictStatistics(Long companionId);
    void evictTagDict();
}
