package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;


@Data
public class RecommendItemUpsertDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String targetType;
    private Long targetId;
    private String title;
    private String coverUrl;
    private Integer sortOrder;
    private TimeWindowDTO timeWindow;
    private String status;
}
