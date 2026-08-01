package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class TopicDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long topicId;
    private String topicCode;
    private String name;
    private String description;
    private String coverUrl;
    private String status;
    private Boolean hotFlag;
    private Integer sortOrder;
    private Long postCount;
    private Long heatScore;
}
