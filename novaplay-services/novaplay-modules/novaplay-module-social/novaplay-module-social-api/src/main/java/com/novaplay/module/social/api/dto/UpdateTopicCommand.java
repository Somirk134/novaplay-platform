package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class UpdateTopicCommand implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long topicId;
    private String name;
    private String description;
    private String coverUrl;
    private Integer sortOrder;
}
