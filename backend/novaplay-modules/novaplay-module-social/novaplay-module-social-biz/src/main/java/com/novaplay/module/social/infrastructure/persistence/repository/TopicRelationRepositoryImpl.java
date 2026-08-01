package com.novaplay.module.social.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.social.domain.repository.TopicRelationRepository;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialTopicRelationDO;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialTopicRelationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class TopicRelationRepositoryImpl implements TopicRelationRepository {
    private final SocialTopicRelationMapper mapper;

    @Override public void replaceRelations(Long postId, List<Long> topicIds) {
        mapper.delete(Wrappers.lambdaQuery(SocialTopicRelationDO.class).eq(SocialTopicRelationDO::getPostId, postId));
        if (topicIds == null) return;
        for (Long topicId : topicIds) {
            SocialTopicRelationDO row = new SocialTopicRelationDO();
            row.setPostId(postId); row.setTopicId(topicId);
            mapper.insert(row);
        }
    }

    @Override public List<Long> findTopicIdsByPost(Long postId) {
        return mapper.selectList(Wrappers.lambdaQuery(SocialTopicRelationDO.class)
                .eq(SocialTopicRelationDO::getPostId, postId).eq(SocialTopicRelationDO::getDeleted, 0))
                .stream().map(SocialTopicRelationDO::getTopicId).toList();
    }

    @Override public List<Long> findPostIdsByTopic(Long topicId, int offset, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SocialTopicRelationDO.class)
                .eq(SocialTopicRelationDO::getTopicId, topicId).eq(SocialTopicRelationDO::getDeleted, 0)
                .orderByDesc(SocialTopicRelationDO::getId).last("LIMIT " + offset + "," + limit))
                .stream().map(SocialTopicRelationDO::getPostId).toList();
    }

    @Override public long countPostsByTopic(Long topicId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialTopicRelationDO.class)
                .eq(SocialTopicRelationDO::getTopicId, topicId).eq(SocialTopicRelationDO::getDeleted, 0));
    }
}
