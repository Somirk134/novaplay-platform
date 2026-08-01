package com.novaplay.module.social.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.api.dto.*;
import com.novaplay.module.social.api.event.SocialEventTopics;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.event.TopicChangedDomainEvent;
import com.novaplay.module.social.domain.gateway.SocialCacheGateway;
import com.novaplay.module.social.domain.model.Topic;
import com.novaplay.module.social.domain.model.TopicFactory;
import com.novaplay.module.social.domain.model.vo.SortOrder;
import com.novaplay.module.social.domain.repository.TopicRepository;
import com.novaplay.module.social.domain.service.TopicDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class TopicApplicationService {
    private final TopicRepository topicRepository;
    private final TopicDomainService topicDomainService;
    private final SocialCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;

    @Transactional(rollbackFor = Exception.class)
    public Long create(CreateTopicCommand cmd) {
        if (topicRepository.existsByCode(cmd.getTopicCode())) {
            throw new BusinessException(SocialErrorCode.DUPLICATE_TOPIC_CODE);
        }
        Topic topic = TopicFactory.create(cmd.getTopicCode(), cmd.getName(), cmd.getDescription(),
                cmd.getCoverUrl(), cmd.getSortOrder());
        topic = topicRepository.save(topic);
        publish(topic);
        return topic.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(UpdateTopicCommand cmd) {
        Topic topic = topicDomainService.require(cmd.getTopicId());
        topic.update(cmd.getName(), cmd.getDescription(), cmd.getCoverUrl(),
                cmd.getSortOrder() == null ? null : SortOrder.of(cmd.getSortOrder()));
        topicRepository.update(topic);
        publish(topic);
    }

    @Transactional(rollbackFor = Exception.class)
    public void enable(EnableTopicCommand cmd) {
        OnlineTopicCommand online = new OnlineTopicCommand();
        online.setTopicId(cmd.getTopicId());
        online(online);
    }

    @Transactional(rollbackFor = Exception.class)
    public void disable(DisableTopicCommand cmd) {
        OfflineTopicCommand offline = new OfflineTopicCommand();
        offline.setTopicId(cmd.getTopicId());
        offline(offline);
    }

    @Transactional(rollbackFor = Exception.class)
    public void online(OnlineTopicCommand cmd) {
        Topic topic = topicDomainService.require(cmd.getTopicId());
        topic.online();
        topicRepository.update(topic);
        publish(topic);
    }

    @Transactional(rollbackFor = Exception.class)
    public void offline(OfflineTopicCommand cmd) {
        Topic topic = topicDomainService.require(cmd.getTopicId());
        topic.offline();
        topicRepository.update(topic);
        publish(topic);
    }

    @Transactional(rollbackFor = Exception.class)
    public void markHot(MarkTopicHotCommand cmd) {
        Topic topic = topicDomainService.require(cmd.getTopicId());
        topic.markHot(Boolean.TRUE.equals(cmd.getHotFlag()),
                cmd.getSortOrder() == null ? null : SortOrder.of(cmd.getSortOrder()));
        topicRepository.update(topic);
        publish(topic);
    }

    private void publish(Topic topic) {
        eventPublisher.publish(new TopicChangedDomainEvent(topic.getId(), topic.getStatus().name(), topic.isHotFlag()));
        Map<String, Object> payload = new HashMap<>();
        payload.put("topicId", topic.getId()); payload.put("status", topic.getStatus().name());
        payload.put("hotFlag", topic.isHotFlag()); payload.put("timestamp", LocalDateTime.now());
        outboxService.enqueue("TopicChanged", SocialEventTopics.TOPIC_CHANGED, payload);
        cacheGateway.evictTopic(topic.getId());
        cacheGateway.evictTopicHot();
    }
}
