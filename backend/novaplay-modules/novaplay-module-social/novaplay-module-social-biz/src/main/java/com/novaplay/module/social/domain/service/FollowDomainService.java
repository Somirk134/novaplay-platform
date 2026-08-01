package com.novaplay.module.social.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.model.Follow;
import com.novaplay.module.social.domain.repository.FollowRepository;
import java.util.Optional;

public class FollowDomainService {
    private final FollowRepository repository;

    public FollowDomainService(FollowRepository repository) {
        this.repository = repository;
    }

    public Follow require(Long id) {
        return repository.findById(id).orElseThrow(() -> new BusinessException(SocialErrorCode.FOLLOW_NOT_FOUND));
    }

    public Optional<Follow> find(Long id) {
        return repository.findById(id);
    }
}
