package com.novaplay.module.governance.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.governance.domain.model.ReviewTag;
import com.novaplay.module.governance.domain.repository.ReviewTagRepository;
import com.novaplay.module.governance.infrastructure.converter.ReviewPersistenceConverter;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReviewTagDO;
import com.novaplay.module.governance.infrastructure.persistence.mapper.GovReviewTagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class ReviewTagRepositoryImpl implements ReviewTagRepository {

    private final GovReviewTagMapper mapper;

    @Override
    public void saveBatch(Long reviewId, List<ReviewTag> tags) {
        if (tags == null || tags.isEmpty()) return;
        for (ReviewTag tag : tags) {
            mapper.insert(ReviewPersistenceConverter.toTagDO(tag, reviewId));
        }
    }

    @Override
    public List<ReviewTag> findByReviewId(Long reviewId) {
        return mapper.selectList(Wrappers.lambdaQuery(GovReviewTagDO.class)
                        .eq(GovReviewTagDO::getReviewId, reviewId))
                .stream().map(ReviewPersistenceConverter::toTagDomain).toList();
    }
}
