package com.novaplay.module.social.domain.enums;

import com.novaplay.common.enums.ErrorCode;

public enum SocialErrorCode implements ErrorCode {
    POST_NOT_FOUND(102101, "动态不存在"),
    INVALID_POST_STATUS(102102, "动态状态不允许该操作"),
    COMMENT_NOT_FOUND(102103, "评论不存在"),
    INVALID_COMMENT_STATUS(102104, "评论状态不允许该操作"),
    LIKE_NOT_FOUND(102105, "点赞记录不存在"),
    FAVORITE_NOT_FOUND(102106, "收藏不存在"),
    FOLLOW_NOT_FOUND(102107, "关注关系不存在"),
    TOPIC_NOT_FOUND(102108, "话题不存在"),
    DUPLICATE_TOPIC_CODE(102109, "话题编码已存在"),
    INVALID_TOPIC_STATUS(102110, "话题状态不允许该操作"),
    PERMISSION_DENIED(102111, "无权操作"),
    INVALID_TARGET_TYPE(102112, "无效的目标类型"),
    INVALID_FOLLOW_TYPE(102113, "无效的关注类型"),
    INVALID_FEED_TYPE(102114, "无效的 Feed 类型"),
    CONTENT_EMPTY(102115, "内容不能为空"),
    GOVERNANCE_REPORT_UNAVAILABLE(102116, "治理域举报契约尚未支持 POST/COMMENT"),
    ALREADY_LIKED(102117, "已点赞"),
    ALREADY_FAVORITED(102118, "已收藏"),
    ALREADY_FOLLOWING(102119, "已关注");

    private final int code;
    private final String message;

    SocialErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override public int getCode() { return code; }
    @Override public String getMessage() { return message; }
}
