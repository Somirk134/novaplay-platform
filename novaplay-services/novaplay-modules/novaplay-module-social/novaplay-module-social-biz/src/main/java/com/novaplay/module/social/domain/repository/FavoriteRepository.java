package com.novaplay.module.social.domain.repository;

import com.novaplay.module.social.domain.model.*;
import java.util.*;

public interface FavoriteRepository {

    Optional<Favorite> findById(Long id);
    Optional<Favorite> findByUserAndPost(Long userId, Long postId);
    boolean exists(Long userId, Long postId);
    List<Favorite> findByUser(Long userId, int offset, int limit);
    long countByUser(Long userId);
    Favorite save(Favorite favorite);
    void update(Favorite favorite);

}
