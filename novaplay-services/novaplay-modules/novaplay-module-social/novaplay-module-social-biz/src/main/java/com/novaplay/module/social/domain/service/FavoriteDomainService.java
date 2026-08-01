package com.novaplay.module.social.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.model.Favorite;
import com.novaplay.module.social.domain.repository.FavoriteRepository;
import java.util.Optional;

public class FavoriteDomainService {
    private final FavoriteRepository repository;

    public FavoriteDomainService(FavoriteRepository repository) {
        this.repository = repository;
    }

    public Favorite require(Long id) {
        return repository.findById(id).orElseThrow(() -> new BusinessException(SocialErrorCode.FAVORITE_NOT_FOUND));
    }

    public Optional<Favorite> find(Long id) {
        return repository.findById(id);
    }
}
