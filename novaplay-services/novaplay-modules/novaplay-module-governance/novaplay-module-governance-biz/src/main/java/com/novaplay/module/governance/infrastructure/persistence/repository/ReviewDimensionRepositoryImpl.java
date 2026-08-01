package com.novaplay.module.governance.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.governance.domain.model.ReviewDimension;
import com.novaplay.module.governance.domain.repository.ReviewDimensionRepository;
import com.novaplay.module.governance.infrastructure.converter.ReviewPersistenceConverter;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReviewDimensionDO;
import com.novaplay.module.governance.infrastructure.persistence.mapper.GovReviewDimensionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class ReviewDimensionRepositoryImpl implements ReviewDimensionRepository {

    private final GovReviewDimensionMapper mapper;

    @Override
    public void saveBatch(Long reviewId, List<ReviewDimension> dimensions) {
        if (dimensions == null || dimensions.isEmpty()) return;
        for (ReviewDimension dim : dimensions) {
            mapper.insert(ReviewPersistenceConverter.toDimensionDO(dim, reviewId));
        }
    }

    @Override
    public List<ReviewDimension> findByReviewId(Long reviewId) {
        return mapper.selectList(Wrappers.lambdaQuery(GovReviewDimensionDO.class)
                        .eq(GovReviewDimensionDO::getReviewId, reviewId))
                .stream().map(ReviewPersistenceConverter::toDimensionDomain).toList();
    }
}
