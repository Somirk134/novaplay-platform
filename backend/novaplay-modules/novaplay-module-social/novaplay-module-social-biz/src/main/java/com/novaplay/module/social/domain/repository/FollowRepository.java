package com.novaplay.module.social.domain.repository;

import com.novaplay.module.social.domain.model.*;
import java.util.*;

public interface FollowRepository {

    Optional<Follow> findById(Long id);
    Optional<Follow> findPair(Long followerId, String followType, Long targetId);
    boolean exists(Long followerId, String followType, Long targetId);
    List<Follow> findFollowers(String followType, Long targetId, int offset, int limit);
    long countFollowers(String followType, Long targetId);
    List<Follow> findFollowing(Long followerId, String followType, int offset, int limit);
    long countFollowing(Long followerId, String followType);
    long countAll();
    Follow save(Follow follow);
    void update(Follow follow);

}
