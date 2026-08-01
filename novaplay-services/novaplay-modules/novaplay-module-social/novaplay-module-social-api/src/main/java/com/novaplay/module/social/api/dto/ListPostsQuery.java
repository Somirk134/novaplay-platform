package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class ListPostsQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long authorId;
    private Long topicId;
    private String status;
    private String visibility;
    private Integer page;
    private Integer size;
    private String sort;
}
