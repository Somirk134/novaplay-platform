package com.novaplay.module.social.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PostTag {
    private Long id;
    private Long postId;
    private Long topicId;
    private boolean deleted;

    public void markDeleted() { this.deleted = true; }
}
