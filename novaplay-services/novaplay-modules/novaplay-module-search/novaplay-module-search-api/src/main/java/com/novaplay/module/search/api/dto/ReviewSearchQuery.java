package com.novaplay.module.search.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class ReviewSearchQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String keyword;
    private Long companionId;
    private Integer page;
    private Integer size;
}
