package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class BannerDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long bannerId;
    private String slotCode;
    private String title;
    private String imageUrl;
    private String linkType;
    private String linkValue;
    private Integer sortOrder;
    private java.time.LocalDateTime startAt;
    private java.time.LocalDateTime endAt;
    private String status;
}
