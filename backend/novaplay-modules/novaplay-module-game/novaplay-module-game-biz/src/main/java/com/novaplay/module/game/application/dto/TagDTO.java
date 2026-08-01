package com.novaplay.module.game.application.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TagDTO {

    private Long tagId;
    private Long gameId;
    private String tagCode;
    private String tagName;
    private int sortOrder;
    private String status;
}
