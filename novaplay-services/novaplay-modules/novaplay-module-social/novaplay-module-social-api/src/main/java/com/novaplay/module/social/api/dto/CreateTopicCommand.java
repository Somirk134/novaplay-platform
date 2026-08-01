package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class CreateTopicCommand implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String topicCode;
    private String name;
    private String description;
    private String coverUrl;
    private Integer sortOrder;
}
