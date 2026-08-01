package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.ServiceStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CompanionService {

    private Long id;
    private Long companionId;
    private Long companionGameId;
    private Long gameId;
    private String serviceNo;
    private String serviceTitle;
    private String serviceDesc;
    private String coverUrl;
    private ServiceStatus status;
    private Long auditTaskId;
    private String rejectReason;
    private LocalDateTime onShelfAt;
    private LocalDateTime offShelfAt;
    private int sortOrder;
    @Builder.Default
    private List<ServicePrice> prices = new ArrayList<>();

    public static CompanionService create(Long companionId, Long companionGameId, Long gameId,
                                          String serviceNo, String title) {
        return CompanionService.builder()
                .companionId(companionId)
                .companionGameId(companionGameId)
                .gameId(gameId)
                .serviceNo(serviceNo)
                .serviceTitle(title)
                .status(ServiceStatus.DRAFT)
                .sortOrder(0)
                .prices(new ArrayList<>())
                .build();
    }

    public void updateInfo(String title, String desc, String coverUrl) {
        this.serviceTitle = title;
        this.serviceDesc = desc;
        this.coverUrl = coverUrl;
    }

    public void addPrice(ServicePrice price) {
        prices.add(price);
    }

    public void publish(LocalDateTime at) {
        if (status != ServiceStatus.DRAFT && status != ServiceStatus.OFF_SHELF) {
            throw new BusinessException(CompanionErrorCode.INVALID_SERVICE_STATUS);
        }
        this.status = ServiceStatus.ON_SHELF;
        this.onShelfAt = at;
    }

    public void unpublish(LocalDateTime at) {
        if (status != ServiceStatus.ON_SHELF) {
            throw new BusinessException(CompanionErrorCode.INVALID_SERVICE_STATUS);
        }
        this.status = ServiceStatus.OFF_SHELF;
        this.offShelfAt = at;
    }

    public List<ServicePrice> prices() {
        return Collections.unmodifiableList(prices);
    }
}
