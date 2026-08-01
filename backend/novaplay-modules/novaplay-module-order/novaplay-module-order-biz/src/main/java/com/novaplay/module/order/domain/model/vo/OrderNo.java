package com.novaplay.module.order.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.order.domain.enums.OrderErrorCode;

public record OrderNo(String value) {

    public OrderNo {
        if (value == null || value.isBlank()) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
    }

    public static OrderNo of(String value) {
        return new OrderNo(value);
    }
}
