package com.novaplay.module.social.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.model.Like;
import com.novaplay.module.social.domain.repository.LikeRepository;
import java.util.Optional;

public class LikeDomainService {
    private final LikeRepository repository;

    public LikeDomainService(LikeRepository repository) {
        this.repository = repository;
    }

    public Like require(Long id) {
        return repository.findById(id).orElseThrow(() -> new BusinessException(SocialErrorCode.LIKE_NOT_FOUND));
    }

    public Optional<Like> find(Long id) {
        return repository.findById(id);
    }
}
