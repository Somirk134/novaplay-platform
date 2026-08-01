package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class StartupPageDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long startupPageId;
    private String platform;
    private String title;
    private String mediaUrl;
    private String mediaType;
    private Integer displaySeconds;
    private Integer skipSeconds;
    private String linkType;
    private String linkValue;
    private java.time.LocalDateTime startAt;
    private java.time.LocalDateTime endAt;
    private String status;
    private Integer sortOrder;
}
