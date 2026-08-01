package com.novaplay.module.social.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.repository.FavoriteRepository;
import com.novaplay.module.social.infrastructure.converter.SocialPersistenceConverter;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialFavoriteDO;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialFavoriteMapper;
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
public class FavoriteRepositoryImpl implements FavoriteRepository {
    private final SocialFavoriteMapper mapper;

    @Override public Optional<Favorite> findById(Long id) {
        return Optional.ofNullable(SocialPersistenceConverter.toFavorite(mapper.selectById(id)));
    }
    @Override public Optional<Favorite> findByUserAndPost(Long userId, Long postId) {
        return Optional.ofNullable(SocialPersistenceConverter.toFavorite(mapper.selectOne(Wrappers.lambdaQuery(SocialFavoriteDO.class)
                .eq(SocialFavoriteDO::getUserId, userId).eq(SocialFavoriteDO::getPostId, postId).last("LIMIT 1"))));
    }
    @Override public boolean exists(Long userId, Long postId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialFavoriteDO.class)
                .eq(SocialFavoriteDO::getUserId, userId).eq(SocialFavoriteDO::getPostId, postId)
                .eq(SocialFavoriteDO::getDeleted, 0)) > 0;
    }
    @Override public List<Favorite> findByUser(Long userId, int offset, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SocialFavoriteDO.class)
                .eq(SocialFavoriteDO::getUserId, userId).eq(SocialFavoriteDO::getDeleted, 0)
                .orderByDesc(SocialFavoriteDO::getFavoritedAt).last("LIMIT " + offset + "," + limit))
                .stream().map(SocialPersistenceConverter::toFavorite).toList();
    }
    @Override public long countByUser(Long userId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialFavoriteDO.class)
                .eq(SocialFavoriteDO::getUserId, userId).eq(SocialFavoriteDO::getDeleted, 0));
    }
    @Override public Favorite save(Favorite favorite) {
        SocialFavoriteDO row = SocialPersistenceConverter.toFavoriteDO(favorite);
        mapper.insert(row);
        return SocialPersistenceConverter.toFavorite(row);
    }
    @Override public void update(Favorite favorite) { mapper.updateById(SocialPersistenceConverter.toFavoriteDO(favorite)); }

}
