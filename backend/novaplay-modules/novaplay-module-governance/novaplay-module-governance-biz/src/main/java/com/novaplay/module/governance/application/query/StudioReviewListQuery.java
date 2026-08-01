package com.novaplay.module.governance.application.query;

import lombok.Data;

@Data
public class StudioReviewListQuery {
    private Long studioId; private int page; private int size; private String sort;
}
