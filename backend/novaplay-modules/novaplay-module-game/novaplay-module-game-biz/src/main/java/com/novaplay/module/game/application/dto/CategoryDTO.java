package com.novaplay.module.game.application.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategoryDTO {

    private Long categoryId;
    private String categoryCode;
    private String categoryName;
    private String iconUrl;
    private int sortOrder;
    private String status;
}
