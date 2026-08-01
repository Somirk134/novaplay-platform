package com.novaplay.module.governance.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.governance.domain.enums.ReplyStatus;
import com.novaplay.module.governance.domain.model.ReviewReply;
import com.novaplay.module.governance.domain.repository.ReviewReplyRepository;
import com.novaplay.module.governance.infrastructure.converter.ReviewPersistenceConverter;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReviewReplyDO;
import com.novaplay.module.governance.infrastructure.persistence.mapper.GovReviewReplyMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class ReviewReplyRepositoryImpl implements ReviewReplyRepository {

    private final GovReviewReplyMapper mapper;

    @Override
    public ReviewReply save(ReviewReply reply) {
        GovReviewReplyDO d = ReviewPersistenceConverter.toReplyDO(reply);
        mapper.insert(d);
        return ReviewPersistenceConverter.toReplyDomain(d);
    }

    @Override
    public Optional<ReviewReply> findByReviewId(Long reviewId) {
        GovReviewReplyDO row = mapper.selectOne(Wrappers.lambdaQuery(GovReviewReplyDO.class)
                .eq(GovReviewReplyDO::getReviewId, reviewId).last("LIMIT 1"));
        return row == null ? Optional.empty() : Optional.of(ReviewPersistenceConverter.toReplyDomain(row));
    }

    @Override
    public void softDelete(Long replyId) {
        GovReviewReplyDO d = new GovReviewReplyDO();
        d.setId(replyId);
        d.setReplyStatus(ReplyStatus.DELETED.name());
        mapper.updateById(d);
    }
}
