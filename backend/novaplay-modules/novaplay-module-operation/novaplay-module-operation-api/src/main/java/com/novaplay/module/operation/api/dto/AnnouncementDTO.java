package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class AnnouncementDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long announcementId;
    private String title;
    private String content;
    private String category;
    private String status;
    private Boolean pinned;
    private Integer pinOrder;
    private java.time.LocalDateTime publishedAt;
    private Long readCount;
    private String coverUrl;
}
