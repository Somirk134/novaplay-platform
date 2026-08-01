package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class GetFeedQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String feedType;
    private Long ownerId;
    private String cursor;
    private Integer size;
}
