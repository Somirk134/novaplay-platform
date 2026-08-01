package com.novaplay.module.social.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.model.Comment;
import com.novaplay.module.social.domain.repository.CommentRepository;
import java.util.Optional;

public class CommentDomainService {
    private final CommentRepository repository;

    public CommentDomainService(CommentRepository repository) {
        this.repository = repository;
    }

    public Comment require(Long id) {
        return repository.findById(id).orElseThrow(() -> new BusinessException(SocialErrorCode.COMMENT_NOT_FOUND));
    }

    public Optional<Comment> find(Long id) {
        return repository.findById(id);
    }
}
