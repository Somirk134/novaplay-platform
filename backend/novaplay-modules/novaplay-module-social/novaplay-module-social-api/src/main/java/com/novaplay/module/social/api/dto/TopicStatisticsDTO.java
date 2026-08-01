package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class TopicStatisticsDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long topicId;
    private Long postCount;
    private Long heatScore;
}
