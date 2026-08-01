package com.novaplay.module.studio.domain.gateway;

public interface StudioCacheGateway {
    void evictDetail(Long studioId);
    void evictMember(Long studioId);
    void evictNotice(Long studioId);
    void evictStatistics(Long studioId);
    void evictRecommend();
    void evictHot();
}
