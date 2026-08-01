package com.novaplay.module.social.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.model.Topic;
import com.novaplay.module.social.domain.repository.TopicRepository;
import java.util.Optional;

public class TopicDomainService {
    private final TopicRepository repository;

    public TopicDomainService(TopicRepository repository) {
        this.repository = repository;
    }

    public Topic require(Long id) {
        return repository.findById(id).orElseThrow(() -> new BusinessException(SocialErrorCode.TOPIC_NOT_FOUND));
    }

    public Optional<Topic> find(Long id) {
        return repository.findById(id);
    }
}
