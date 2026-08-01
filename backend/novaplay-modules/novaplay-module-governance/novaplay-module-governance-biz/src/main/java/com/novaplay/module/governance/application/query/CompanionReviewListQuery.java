package com.novaplay.module.governance.application.query;

import lombok.Data;

@Data
public class CompanionReviewListQuery {
    private Long companionId; private int page; private int size; private String sort;
}
