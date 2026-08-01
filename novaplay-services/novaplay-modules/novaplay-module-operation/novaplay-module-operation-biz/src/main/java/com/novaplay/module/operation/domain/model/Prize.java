package com.novaplay.module.operation.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Prize {
    private Long id;
    private Long campaignId;
    private String prizeCode;
    private String prizeName;
    private String prizeType;
    private String prizeValueJson;
    private int sortOrder;
    private String status;
    private PrizeStock stock;
}
