package com.novaplay.module.operation.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PrizeStock {
    private Long id;
    private Long prizeId;
    private int totalStock;
    private int remainStock;
    private int lockedStock;

    public void deduct(int quantity) {
        if (remainStock < quantity) {
            throw new BusinessException(OperationErrorCode.PRIZE_STOCK_INSUFFICIENT);
        }
        remainStock -= quantity;
    }
}
