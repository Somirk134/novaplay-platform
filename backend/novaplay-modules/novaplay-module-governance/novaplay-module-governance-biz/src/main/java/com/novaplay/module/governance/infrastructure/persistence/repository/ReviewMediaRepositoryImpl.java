package com.novaplay.module.governance.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.governance.domain.model.ReviewMedia;
import com.novaplay.module.governance.domain.repository.ReviewMediaRepository;
import com.novaplay.module.governance.infrastructure.converter.ReviewPersistenceConverter;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReviewMediaDO;
import com.novaplay.module.governance.infrastructure.persistence.mapper.GovReviewMediaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class ReviewMediaRepositoryImpl implements ReviewMediaRepository {

    private final GovReviewMediaMapper mapper;

    @Override
    public void saveBatch(Long reviewId, List<ReviewMedia> media) {
        if (media == null || media.isEmpty()) return;
        for (ReviewMedia m : media) {
            mapper.insert(ReviewPersistenceConverter.toMediaDO(m, reviewId));
        }
    }

    @Override
    public List<ReviewMedia> findByReviewId(Long reviewId) {
        return mapper.selectList(Wrappers.lambdaQuery(GovReviewMediaDO.class)
                        .eq(GovReviewMediaDO::getReviewId, reviewId))
                .stream().map(ReviewPersistenceConverter::toMediaDomain).toList();
    }

    @Override
    public void softDeleteByReviewId(Long reviewId) {
        mapper.delete(Wrappers.lambdaQuery(GovReviewMediaDO.class).eq(GovReviewMediaDO::getReviewId, reviewId));
    }
}
