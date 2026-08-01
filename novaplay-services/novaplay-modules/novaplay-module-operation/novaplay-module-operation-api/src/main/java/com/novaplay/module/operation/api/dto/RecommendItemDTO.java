package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class RecommendItemDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long itemId;
    private String targetType;
    private Long targetId;
    private String title;
    private String coverUrl;
    private Integer sortOrder;
    private java.time.LocalDateTime startAt;
    private java.time.LocalDateTime endAt;
    private String status;
}
