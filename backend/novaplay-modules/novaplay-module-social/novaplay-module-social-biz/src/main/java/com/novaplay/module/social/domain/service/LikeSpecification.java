package com.novaplay.module.social.domain.service;

import com.novaplay.module.social.domain.model.*;

public final class LikeSpecification {
    private LikeSpecification() {}

    public static boolean isActive(Like like) {
        return like != null && like.isActive() && !like.isDeleted();
    }

}
