package com.novaplay.module.operation.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class BannerDisabledEvent extends AbstractDomainEvent {
    private final Long bannerId;
    private final String slotCode;

    public BannerDisabledEvent(Long bannerId, String slotCode) {
        this.bannerId = bannerId;
        this.slotCode = slotCode;
    }

    @Override public String getAggregateId() { return String.valueOf(bannerId); }
    @Override public String getAggregateType() { return "Banner"; }
}
