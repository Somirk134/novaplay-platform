package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class ListFollowersQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String followType;
    private Long targetId;
    private Integer page;
    private Integer size;
}
