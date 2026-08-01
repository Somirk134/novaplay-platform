package com.novaplay.module.operation.domain.model;

import com.novaplay.module.operation.domain.model.vo.TargetRef;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RecommendItem {
    private Long id;
    private Long slotId;
    private TargetRef targetRef;
    private String title;
    private String coverUrl;
    private int sortOrder;
    private TimeWindow timeWindow;
    private String status;
    private String extJson;
}
