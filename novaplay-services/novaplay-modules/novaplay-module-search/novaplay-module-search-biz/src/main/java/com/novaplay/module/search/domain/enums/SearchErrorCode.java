package com.novaplay.module.search.domain.enums;

import com.novaplay.common.enums.ErrorCode;

public enum SearchErrorCode implements ErrorCode {
    SEARCH_HISTORY_NOT_FOUND(102001, "搜索历史不存在"),
    SEARCH_TAG_NOT_FOUND(102002, "搜索标签不存在"),
    HOT_KEYWORD_NOT_FOUND(102003, "热门词不存在"),
    INVALID_SEARCH_TYPE(102004, "无效的搜索类型"),
    KEYWORD_EMPTY(102005, "搜索关键词不能为空"),
    PERMISSION_DENIED(102006, "无权操作"),
    INVALID_TAG_STATUS(102007, "标签状态不允许该操作"),
    DUPLICATE_TAG_RELATION(102008, "标签关联已存在"),
    INVALID_HOT_KEYWORD_STATUS(102009, "热词状态不允许该操作");

    private final int code;
    private final String message;

    SearchErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override public int getCode() { return code; }
    @Override public String getMessage() { return message; }
}
