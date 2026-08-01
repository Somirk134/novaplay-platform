package com.novaplay.module.social.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.repository.FeedProjectionRepository;
import com.novaplay.module.social.infrastructure.converter.SocialPersistenceConverter;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialFeedProjectionDO;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialFeedProjectionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class FeedProjectionRepositoryImpl implements FeedProjectionRepository {
    private final SocialFeedProjectionMapper mapper;

    @Override public Optional<FeedItem> findByKey(String feedType, Long ownerId, Long postId) {
        return Optional.ofNullable(SocialPersistenceConverter.toFeed(mapper.selectOne(Wrappers.lambdaQuery(SocialFeedProjectionDO.class)
                .eq(SocialFeedProjectionDO::getFeedType, feedType).eq(SocialFeedProjectionDO::getOwnerId, ownerId)
                .eq(SocialFeedProjectionDO::getPostId, postId).eq(SocialFeedProjectionDO::getDeleted, 0).last("LIMIT 1"))));
    }
    @Override public List<FeedItem> findFeed(String feedType, Long ownerId, Long cursorScore, int limit) {
        var q = Wrappers.lambdaQuery(SocialFeedProjectionDO.class)
                .eq(SocialFeedProjectionDO::getFeedType, feedType).eq(SocialFeedProjectionDO::getOwnerId, ownerId)
                .eq(SocialFeedProjectionDO::getDeleted, 0);
        if (cursorScore != null) q.lt(SocialFeedProjectionDO::getScore, cursorScore);
        q.orderByDesc(SocialFeedProjectionDO::getScore, SocialFeedProjectionDO::getPublishedAt).last("LIMIT " + limit);
        return mapper.selectList(q).stream().map(SocialPersistenceConverter::toFeed).toList();
    }
    @Override public FeedItem upsert(FeedItem item) {
        Optional<FeedItem> existing = findByKey(item.getFeedType().name(), item.getOwnerId(), item.getPostId());
        if (existing.isPresent()) {
            FeedItem cur = existing.get();
            cur.updateScore(item.getScore());
            mapper.updateById(SocialPersistenceConverter.toFeedDO(FeedItem.builder()
                    .id(cur.getId()).feedType(item.getFeedType()).ownerId(item.getOwnerId())
                    .postId(item.getPostId()).authorId(item.getAuthorId()).score(item.getScore())
                    .publishedAt(item.getPublishedAt()).extJson(item.getExtJson()).deleted(false).build()));
            return findByKey(item.getFeedType().name(), item.getOwnerId(), item.getPostId()).orElse(item);
        }
        SocialFeedProjectionDO row = SocialPersistenceConverter.toFeedDO(item);
        mapper.insert(row);
        return SocialPersistenceConverter.toFeed(row);
    }
    @Override public void deleteByKey(String feedType, Long ownerId, Long postId) {
        findByKey(feedType, ownerId, postId).ifPresent(item -> {
            item.markDeleted();
            mapper.updateById(SocialPersistenceConverter.toFeedDO(item));
        });
    }
    @Override public void deleteByPost(Long postId) {
        List<SocialFeedProjectionDO> rows = mapper.selectList(Wrappers.lambdaQuery(SocialFeedProjectionDO.class)
                .eq(SocialFeedProjectionDO::getPostId, postId).eq(SocialFeedProjectionDO::getDeleted, 0));
        for (SocialFeedProjectionDO row : rows) {
            row.setDeleted(1);
            mapper.updateById(row);
        }
    }

}
