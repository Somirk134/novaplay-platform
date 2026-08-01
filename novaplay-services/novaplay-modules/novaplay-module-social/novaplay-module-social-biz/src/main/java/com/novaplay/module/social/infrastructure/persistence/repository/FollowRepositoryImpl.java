package com.novaplay.module.social.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.repository.FollowRepository;
import com.novaplay.module.social.infrastructure.converter.SocialPersistenceConverter;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialFollowDO;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialFollowMapper;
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
public class FollowRepositoryImpl implements FollowRepository {
    private final SocialFollowMapper mapper;

    @Override public Optional<Follow> findById(Long id) {
        return Optional.ofNullable(SocialPersistenceConverter.toFollow(mapper.selectById(id)));
    }
    @Override public Optional<Follow> findPair(Long followerId, String followType, Long targetId) {
        return Optional.ofNullable(SocialPersistenceConverter.toFollow(mapper.selectOne(Wrappers.lambdaQuery(SocialFollowDO.class)
                .eq(SocialFollowDO::getFollowerId, followerId).eq(SocialFollowDO::getFollowType, followType)
                .eq(SocialFollowDO::getFollowTargetId, targetId).last("LIMIT 1"))));
    }
    @Override public boolean exists(Long followerId, String followType, Long targetId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialFollowDO.class)
                .eq(SocialFollowDO::getFollowerId, followerId).eq(SocialFollowDO::getFollowType, followType)
                .eq(SocialFollowDO::getFollowTargetId, targetId).eq(SocialFollowDO::getDeleted, 0)) > 0;
    }
    @Override public List<Follow> findFollowers(String followType, Long targetId, int offset, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SocialFollowDO.class)
                .eq(SocialFollowDO::getFollowType, followType).eq(SocialFollowDO::getFollowTargetId, targetId)
                .eq(SocialFollowDO::getDeleted, 0).orderByDesc(SocialFollowDO::getFollowedAt)
                .last("LIMIT " + offset + "," + limit))
                .stream().map(SocialPersistenceConverter::toFollow).toList();
    }
    @Override public long countFollowers(String followType, Long targetId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialFollowDO.class)
                .eq(SocialFollowDO::getFollowType, followType).eq(SocialFollowDO::getFollowTargetId, targetId)
                .eq(SocialFollowDO::getDeleted, 0));
    }
    @Override public List<Follow> findFollowing(Long followerId, String followType, int offset, int limit) {
        var q = Wrappers.lambdaQuery(SocialFollowDO.class)
                .eq(SocialFollowDO::getFollowerId, followerId).eq(SocialFollowDO::getDeleted, 0);
        if (followType != null) q.eq(SocialFollowDO::getFollowType, followType);
        q.orderByDesc(SocialFollowDO::getFollowedAt).last("LIMIT " + offset + "," + limit);
        return mapper.selectList(q).stream().map(SocialPersistenceConverter::toFollow).toList();
    }
    @Override public long countFollowing(Long followerId, String followType) {
        var q = Wrappers.lambdaQuery(SocialFollowDO.class)
                .eq(SocialFollowDO::getFollowerId, followerId).eq(SocialFollowDO::getDeleted, 0);
        if (followType != null) q.eq(SocialFollowDO::getFollowType, followType);
        return mapper.selectCount(q);
    }
    @Override public long countAll() {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialFollowDO.class).eq(SocialFollowDO::getDeleted, 0));
    }
    @Override public Follow save(Follow follow) {
        SocialFollowDO row = SocialPersistenceConverter.toFollowDO(follow);
        mapper.insert(row);
        return SocialPersistenceConverter.toFollow(row);
    }
    @Override public void update(Follow follow) { mapper.updateById(SocialPersistenceConverter.toFollowDO(follow)); }

}
