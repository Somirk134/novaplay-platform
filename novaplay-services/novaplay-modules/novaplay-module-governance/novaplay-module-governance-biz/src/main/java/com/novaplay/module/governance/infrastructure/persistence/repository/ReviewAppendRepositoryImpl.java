package com.novaplay.module.governance.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.governance.domain.model.ReviewAppend;
import com.novaplay.module.governance.domain.repository.ReviewAppendRepository;
import com.novaplay.module.governance.infrastructure.converter.ReviewPersistenceConverter;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReviewAppendDO;
import com.novaplay.module.governance.infrastructure.persistence.mapper.GovReviewAppendMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class ReviewAppendRepositoryImpl implements ReviewAppendRepository {

    private final GovReviewAppendMapper mapper;

    @Override
    public ReviewAppend save(ReviewAppend append) {
        GovReviewAppendDO d = ReviewPersistenceConverter.toAppendDO(append);
        mapper.insert(d);
        return ReviewPersistenceConverter.toAppendDomain(d);
    }

    @Override
    public Optional<ReviewAppend> findByReviewId(Long reviewId) {
        GovReviewAppendDO row = mapper.selectOne(Wrappers.lambdaQuery(GovReviewAppendDO.class)
                .eq(GovReviewAppendDO::getReviewId, reviewId).last("LIMIT 1"));
        return row == null ? Optional.empty() : Optional.of(ReviewPersistenceConverter.toAppendDomain(row));
    }
}
