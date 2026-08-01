package com.novaplay.module.game.application.query;

import com.novaplay.common.pojo.PageQuery;

/**
 * Game list query with optional category filter.
 */
public class GameListQuery extends PageQuery {

    private Long categoryId;
    private String status;

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
