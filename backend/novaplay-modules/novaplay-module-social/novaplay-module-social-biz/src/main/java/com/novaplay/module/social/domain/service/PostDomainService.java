package com.novaplay.module.social.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.model.Post;
import com.novaplay.module.social.domain.repository.PostRepository;
import java.util.Optional;

public class PostDomainService {
    private final PostRepository repository;

    public PostDomainService(PostRepository repository) {
        this.repository = repository;
    }

    public Post require(Long id) {
        return repository.findById(id).orElseThrow(() -> new BusinessException(SocialErrorCode.POST_NOT_FOUND));
    }

    public Optional<Post> find(Long id) {
        return repository.findById(id);
    }
}
