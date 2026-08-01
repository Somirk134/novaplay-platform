package com.novaplay.module.social.domain.repository;

import com.novaplay.module.social.domain.model.*;
import java.util.*;

public interface LikeRepository {

    Optional<Like> findById(Long id);
    Optional<Like> findByUserAndTarget(Long userId, String targetType, Long targetId);
    boolean existsActive(Long userId, String targetType, Long targetId);
    Like save(Like like);
    void update(Like like);
    long countByTarget(String targetType, Long targetId);
    long countAll();

}
