package com.novaplay.module.operation.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class HomeModule {
    private Long id;
    private Long configId;
    private String moduleCode;
    private String moduleType;
    private String title;
    private int sortOrder;
    private boolean visible;
    private String moduleJson;
}
