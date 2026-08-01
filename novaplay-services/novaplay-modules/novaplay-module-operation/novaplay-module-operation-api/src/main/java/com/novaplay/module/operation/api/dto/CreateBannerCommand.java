package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;


@Data
public class CreateBannerCommand implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String slotCode;
    private String title;
    private String imageUrl;
    private LinkTargetDTO link;
    private TimeWindowDTO timeWindow;
    private Integer sortOrder;
}
