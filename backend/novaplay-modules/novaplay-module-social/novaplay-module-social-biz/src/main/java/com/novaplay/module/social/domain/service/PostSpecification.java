package com.novaplay.module.social.domain.service;

import com.novaplay.module.social.domain.model.*;

public final class PostSpecification {
    private PostSpecification() {}

    public static boolean canEnterFeed(Post post) {
        return post != null && post.isPublishedPublic();
    }
    public static boolean isOwner(Post post, Long userId) {
        return post != null && userId != null && userId.equals(post.getAuthorId());
    }

}
