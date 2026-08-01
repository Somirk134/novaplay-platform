package com.novaplay.module.operation.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LinkTarget {
    private final String linkType;
    private final String linkValue;

    public static LinkTarget of(String linkType, String linkValue) {
        String type = linkType == null || linkType.isBlank() ? "NONE" : linkType;
        if (!"NONE".equals(type) && (linkValue == null || linkValue.isBlank())) {
            throw new BusinessException(OperationErrorCode.INVALID_LINK_TARGET);
        }
        return LinkTarget.builder().linkType(type).linkValue(linkValue).build();
    }
}
