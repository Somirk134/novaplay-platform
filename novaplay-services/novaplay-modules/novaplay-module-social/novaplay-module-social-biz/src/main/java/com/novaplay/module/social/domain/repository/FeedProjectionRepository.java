package com.novaplay.module.social.domain.repository;

import com.novaplay.module.social.domain.model.*;
import java.util.*;

public interface FeedProjectionRepository {

    Optional<FeedItem> findByKey(String feedType, Long ownerId, Long postId);
    List<FeedItem> findFeed(String feedType, Long ownerId, Long cursorScore, int limit);
    FeedItem upsert(FeedItem item);
    void deleteByKey(String feedType, Long ownerId, Long postId);
    void deleteByPost(Long postId);

}
