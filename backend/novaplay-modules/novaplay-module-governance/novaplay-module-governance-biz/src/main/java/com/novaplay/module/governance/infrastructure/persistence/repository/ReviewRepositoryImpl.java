package com.novaplay.module.governance.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.governance.domain.model.Review;
import com.novaplay.module.governance.domain.repository.ReviewRepository;
import com.novaplay.module.governance.domain.repository.ReviewSearchCriteria;
import com.novaplay.module.governance.infrastructure.converter.ReviewPersistenceConverter;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.*;
import com.novaplay.module.governance.infrastructure.persistence.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class ReviewRepositoryImpl implements ReviewRepository {

    private final GovReviewMapper reviewMapper;
    private final GovReviewDimensionMapper dimensionMapper;
    private final GovReviewTagMapper tagMapper;
    private final GovReviewMediaMapper mediaMapper;

    @Override
    public Optional<Review> findById(Long id) {
        GovReviewDO row = reviewMapper.selectById(id);
        if (row == null) return Optional.empty();
        return Optional.of(loadAggregate(row));
    }

    @Override
    public Optional<Review> findByOrderId(Long orderId) {
        GovReviewDO row = reviewMapper.selectOne(Wrappers.lambdaQuery(GovReviewDO.class)
                .eq(GovReviewDO::getOrderId, orderId).last("LIMIT 1"));
        if (row == null) return Optional.empty();
        return Optional.of(loadAggregate(row));
    }

    @Override
    public Review save(Review review) {
        GovReviewDO d = ReviewPersistenceConverter.toReviewDO(review);
        reviewMapper.insert(d);
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(Review review) {
        GovReviewDO d = ReviewPersistenceConverter.toReviewDO(review);
        d.setId(review.getId());
        reviewMapper.updateById(d);
    }

    @Override
    public List<Review> search(ReviewSearchCriteria criteria, int offset, int limit) {
        return reviewMapper.selectList(buildQuery(criteria)
                        .orderByDesc(GovReviewDO::getCreateTime)
                        .last("LIMIT " + offset + "," + limit))
                .stream().map(this::loadAggregate).toList();
    }

    @Override
    public long count(ReviewSearchCriteria criteria) {
        return reviewMapper.selectCount(buildQuery(criteria));
    }

    @Override
    public boolean existsByOrderId(Long orderId) {
        return reviewMapper.selectCount(Wrappers.lambdaQuery(GovReviewDO.class)
                .eq(GovReviewDO::getOrderId, orderId)) > 0;
    }

    private Review loadAggregate(GovReviewDO row) {
        List<GovReviewDimensionDO> dims = dimensionMapper.selectList(
                Wrappers.lambdaQuery(GovReviewDimensionDO.class).eq(GovReviewDimensionDO::getReviewId, row.getId()));
        List<GovReviewTagDO> tags = tagMapper.selectList(
                Wrappers.lambdaQuery(GovReviewTagDO.class).eq(GovReviewTagDO::getReviewId, row.getId()));
        List<GovReviewMediaDO> media = mediaMapper.selectList(
                Wrappers.lambdaQuery(GovReviewMediaDO.class).eq(GovReviewMediaDO::getReviewId, row.getId()));
        return ReviewPersistenceConverter.toReviewDomain(row, dims, tags, media);
    }

    private com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<GovReviewDO> buildQuery(
            ReviewSearchCriteria criteria) {
        var q = Wrappers.lambdaQuery(GovReviewDO.class);
        if (criteria.getCompanionId() != null) q.eq(GovReviewDO::getCompanionId, criteria.getCompanionId());
        if (criteria.getStudioId() != null) q.eq(GovReviewDO::getStudioId, criteria.getStudioId());
        if (criteria.getUserId() != null) q.eq(GovReviewDO::getUserId, criteria.getUserId());
        if (criteria.getStatus() != null) q.eq(GovReviewDO::getStatus, criteria.getStatus().name());
        return q;
    }
}
