package com.novaplay.module.studio.domain.gateway;

public interface CompanionGateway {
    boolean isCertified(Long companionId);
    Long getUserId(Long companionId);
    Long getCompanionIdByUserId(Long userId);
    String getCompanionNo(Long companionId);
}
