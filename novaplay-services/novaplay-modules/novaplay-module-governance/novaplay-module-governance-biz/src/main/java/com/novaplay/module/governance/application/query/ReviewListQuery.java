package com.novaplay.module.governance.application.query;

import lombok.Data;

@Data
public class ReviewListQuery {
    private Long userId; private int page; private int size;
}
