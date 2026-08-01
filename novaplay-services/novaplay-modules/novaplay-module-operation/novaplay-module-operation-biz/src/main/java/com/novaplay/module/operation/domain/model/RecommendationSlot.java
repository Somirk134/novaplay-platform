package com.novaplay.module.operation.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.enums.RecommendSlotStatus;
import com.novaplay.module.operation.domain.model.vo.TargetRef;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RecommendationSlot {
    @Builder.Default private List<RecommendItem> items = new ArrayList<>();
    private Long id;
    private String slotCode;
    private String slotName;
    private RecommendSlotStatus status;
    private String description;
    private String extJson;
    private boolean deleted;

    public static RecommendationSlot create(String slotCode, String slotName) {
        return RecommendationSlot.builder()
                .slotCode(slotCode).slotName(slotName)
                .status(RecommendSlotStatus.ENABLED).items(new ArrayList<>()).deleted(false)
                .build();
    }

    public void replaceItems(List<RecommendItem> newItems) {
        items.clear();
        items.addAll(newItems);
    }

    public RecommendItem upsertItem(TargetRef targetRef, String title, String coverUrl,
                                    int sortOrder, TimeWindow timeWindow, String status) {
        boolean dup = items.stream().anyMatch(i ->
                i.getTargetRef().getTargetType().equals(targetRef.getTargetType())
                        && i.getTargetRef().getTargetId().equals(targetRef.getTargetId()));
        if (dup) throw new BusinessException(OperationErrorCode.DUPLICATE_RECOMMEND_ITEM);
        RecommendItem item = RecommendItem.builder()
                .slotId(id).targetRef(targetRef).title(title).coverUrl(coverUrl)
                .sortOrder(sortOrder).timeWindow(timeWindow).status(status == null ? "ONLINE" : status)
                .build();
        items.add(item);
        return item;
    }
}
