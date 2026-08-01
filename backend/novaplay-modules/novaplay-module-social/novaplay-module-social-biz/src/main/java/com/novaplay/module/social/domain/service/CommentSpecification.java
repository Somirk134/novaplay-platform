package com.novaplay.module.social.domain.service;

import com.novaplay.module.social.domain.model.*;

public final class CommentSpecification {
    private CommentSpecification() {}

    public static boolean isActive(Comment comment) {
        return comment != null && !comment.isDeleted()
                && comment.getStatus() == com.novaplay.module.social.domain.enums.CommentStatus.NORMAL;
    }

}
