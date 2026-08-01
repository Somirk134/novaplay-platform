package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class HasLikedQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private String targetType;
    private Long targetId;
}
