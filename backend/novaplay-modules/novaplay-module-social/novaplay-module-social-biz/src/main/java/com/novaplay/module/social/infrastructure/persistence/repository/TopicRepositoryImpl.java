package com.novaplay.module.social.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.repository.TopicRepository;
import com.novaplay.module.social.infrastructure.converter.SocialPersistenceConverter;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialTopicDO;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialTopicMapper;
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
public class TopicRepositoryImpl implements TopicRepository {
    private final SocialTopicMapper mapper;

    @Override public Optional<Topic> findById(Long id) {
        return Optional.ofNullable(SocialPersistenceConverter.toTopic(mapper.selectById(id)));
    }
    @Override public Optional<Topic> findByCode(String topicCode) {
        return Optional.ofNullable(SocialPersistenceConverter.toTopic(mapper.selectOne(Wrappers.lambdaQuery(SocialTopicDO.class)
                .eq(SocialTopicDO::getTopicCode, topicCode).eq(SocialTopicDO::getDeleted, 0).last("LIMIT 1"))));
    }
    @Override public boolean existsByCode(String topicCode) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialTopicDO.class)
                .eq(SocialTopicDO::getTopicCode, topicCode).eq(SocialTopicDO::getDeleted, 0)) > 0;
    }
    @Override public List<Topic> findHot(int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SocialTopicDO.class)
                .eq(SocialTopicDO::getStatus, "ONLINE").eq(SocialTopicDO::getHotFlag, 1)
                .eq(SocialTopicDO::getDeleted, 0).orderByAsc(SocialTopicDO::getSortOrder)
                .orderByDesc(SocialTopicDO::getHeatScore).last("LIMIT " + limit))
                .stream().map(SocialPersistenceConverter::toTopic).toList();
    }
    @Override public List<Topic> findByStatus(String status, int offset, int limit) {
        var q = Wrappers.lambdaQuery(SocialTopicDO.class).eq(SocialTopicDO::getDeleted, 0);
        if (status != null) q.eq(SocialTopicDO::getStatus, status);
        q.orderByAsc(SocialTopicDO::getSortOrder).last("LIMIT " + offset + "," + limit);
        return mapper.selectList(q).stream().map(SocialPersistenceConverter::toTopic).toList();
    }
    @Override public long countByStatus(String status) {
        var q = Wrappers.lambdaQuery(SocialTopicDO.class).eq(SocialTopicDO::getDeleted, 0);
        if (status != null) q.eq(SocialTopicDO::getStatus, status);
        return mapper.selectCount(q);
    }
    @Override public Topic save(Topic topic) {
        SocialTopicDO row = SocialPersistenceConverter.toTopicDO(topic);
        mapper.insert(row);
        return SocialPersistenceConverter.toTopic(row);
    }
    @Override public void update(Topic topic) { mapper.updateById(SocialPersistenceConverter.toTopicDO(topic)); }

}
