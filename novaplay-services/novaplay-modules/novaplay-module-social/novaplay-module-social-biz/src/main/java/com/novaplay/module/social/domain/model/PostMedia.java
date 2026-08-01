package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.enums.AuditStatus;
import com.novaplay.module.social.domain.enums.MediaType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PostMedia {
    private Long id;
    private Long postId;
    private MediaType mediaType;
    private Long ossFileId;
    private String mediaUrl;
    private String coverUrl;
    private Integer width;
    private Integer height;
    private Integer durationMs;
    private int sortOrder;
    private AuditStatus auditStatus;
    private boolean deleted;

    public void markDeleted() { this.deleted = true; }
}
