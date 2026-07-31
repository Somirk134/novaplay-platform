package com.novaplay.module.auth.application.dto;

import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Menu tree node exposed to the frontend router.
 */
@Data
@Builder
public class MenuDTO {

    private Long id;
    private Long parentId;
    private String name;
    private String path;
    private String component;
    private String permission;
    private Integer sortOrder;

    @Builder.Default
    private List<MenuDTO> children = new ArrayList<>();
}
