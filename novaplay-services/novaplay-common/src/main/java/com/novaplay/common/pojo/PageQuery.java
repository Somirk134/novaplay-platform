package com.novaplay.common.pojo;

import com.novaplay.common.constant.CommonConstants;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Unified pagination request.
 */
@Data
public class PageQuery implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Min(1)
    private int pageNum = CommonConstants.DEFAULT_PAGE_NUM;

    @Min(1)
    @Max(CommonConstants.MAX_PAGE_SIZE)
    private int pageSize = CommonConstants.DEFAULT_PAGE_SIZE;

    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
