package com.novaplay.module.social.domain.service;

import com.novaplay.module.social.domain.model.*;

public final class FollowSpecification {
    private FollowSpecification() {}

    public static boolean isActive(Follow follow) {
        return follow != null && !follow.isDeleted();
    }

}
