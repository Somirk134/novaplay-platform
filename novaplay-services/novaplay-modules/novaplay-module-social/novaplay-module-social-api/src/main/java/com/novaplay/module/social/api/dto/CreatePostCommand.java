package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class CreatePostCommand implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long authorId;
    private String content;
    private java.util.List<PostMediaDTO> media;
    private String visibility;
    private Long gameId;
    private Long companionId;
    private Long studioId;
    private java.util.List<Long> topicIds;
    private Boolean submitAudit;
}
