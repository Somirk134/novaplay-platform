package com.novaplay.module.governance.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.governance.domain.model.ReviewLike;
import com.novaplay.module.governance.domain.repository.ReviewLikeRepository;
import com.novaplay.module.governance.infrastructure.converter.ReviewPersistenceConverter;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReviewLikeDO;
import com.novaplay.module.governance.infrastructure.persistence.mapper.GovReviewLikeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class ReviewLikeRepositoryImpl implements ReviewLikeRepository {

    private final GovReviewLikeMapper mapper;

    @Override
    public ReviewLike save(ReviewLike like) {
        GovReviewLikeDO d = ReviewPersistenceConverter.toLikeDO(like);
        mapper.insert(d);
        return ReviewPersistenceConverter.toLikeDomain(d);
    }

    @Override
    public void delete(Long id) {
        mapper.deleteById(id);
    }

    @Override
    public Optional<ReviewLike> findByReviewIdAndUserId(Long reviewId, Long userId) {
        GovReviewLikeDO row = mapper.selectOne(Wrappers.lambdaQuery(GovReviewLikeDO.class)
                .eq(GovReviewLikeDO::getReviewId, reviewId)
                .eq(GovReviewLikeDO::getUserId, userId).last("LIMIT 1"));
        return row == null ? Optional.empty() : Optional.of(ReviewPersistenceConverter.toLikeDomain(row));
    }

    @Override
    public boolean exists(Long reviewId, Long userId) {
        return mapper.selectCount(Wrappers.lambdaQuery(GovReviewLikeDO.class)
                .eq(GovReviewLikeDO::getReviewId, reviewId)
                .eq(GovReviewLikeDO::getUserId, userId)
                .eq(GovReviewLikeDO::getLiked, true)) > 0;
    }

    @Override
    public long countByReviewId(Long reviewId) {
        return mapper.selectCount(Wrappers.lambdaQuery(GovReviewLikeDO.class)
                .eq(GovReviewLikeDO::getReviewId, reviewId)
                .eq(GovReviewLikeDO::getLiked, true));
    }
}
