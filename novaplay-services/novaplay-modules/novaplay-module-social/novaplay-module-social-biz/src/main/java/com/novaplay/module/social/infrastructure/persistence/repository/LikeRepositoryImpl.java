package com.novaplay.module.social.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.repository.LikeRepository;
import com.novaplay.module.social.infrastructure.converter.SocialPersistenceConverter;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialPostLikeDO;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialPostLikeMapper;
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
public class LikeRepositoryImpl implements LikeRepository {
    private final SocialPostLikeMapper mapper;

    @Override public Optional<Like> findById(Long id) {
        return Optional.ofNullable(SocialPersistenceConverter.toLike(mapper.selectById(id)));
    }
    @Override public Optional<Like> findByUserAndTarget(Long userId, String targetType, Long targetId) {
        return Optional.ofNullable(SocialPersistenceConverter.toLike(mapper.selectOne(Wrappers.lambdaQuery(SocialPostLikeDO.class)
                .eq(SocialPostLikeDO::getUserId, userId).eq(SocialPostLikeDO::getTargetType, targetType)
                .eq(SocialPostLikeDO::getTargetId, targetId).last("LIMIT 1"))));
    }
    @Override public boolean existsActive(Long userId, String targetType, Long targetId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialPostLikeDO.class)
                .eq(SocialPostLikeDO::getUserId, userId).eq(SocialPostLikeDO::getTargetType, targetType)
                .eq(SocialPostLikeDO::getTargetId, targetId).eq(SocialPostLikeDO::getStatus, 1)
                .eq(SocialPostLikeDO::getDeleted, 0)) > 0;
    }
    @Override public Like save(Like like) {
        SocialPostLikeDO row = SocialPersistenceConverter.toLikeDO(like);
        mapper.insert(row);
        return SocialPersistenceConverter.toLike(row);
    }
    @Override public void update(Like like) { mapper.updateById(SocialPersistenceConverter.toLikeDO(like)); }
    @Override public long countByTarget(String targetType, Long targetId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialPostLikeDO.class)
                .eq(SocialPostLikeDO::getTargetType, targetType).eq(SocialPostLikeDO::getTargetId, targetId)
                .eq(SocialPostLikeDO::getStatus, 1).eq(SocialPostLikeDO::getDeleted, 0));
    }
    @Override public long countAll() {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialPostLikeDO.class)
                .eq(SocialPostLikeDO::getStatus, 1).eq(SocialPostLikeDO::getDeleted, 0));
    }

}
