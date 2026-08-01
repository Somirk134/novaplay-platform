package com.novaplay.module.search.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class BindSearchTagCommand implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long tagId;
    private String targetType;
    private Long targetId;
}
