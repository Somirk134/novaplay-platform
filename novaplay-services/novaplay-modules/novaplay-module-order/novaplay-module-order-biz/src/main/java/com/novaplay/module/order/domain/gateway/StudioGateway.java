package com.novaplay.module.order.domain.gateway;

public interface StudioGateway {

    boolean isActive(Long studioId);

    String getStudioNo(Long studioId);

    String getStudioName(Long studioId);

    String getLogoUrl(Long studioId);
}
