package com.novaplay.module.marketing.domain.repository;

import com.novaplay.module.marketing.domain.enums.GrowthOwnerType;
import com.novaplay.module.marketing.domain.model.UserGrowth;

import java.util.Optional;

public interface UserGrowthRepository {

    Optional<UserGrowth> findByUserId(Long userId, GrowthOwnerType ownerType);

    UserGrowth save(UserGrowth userGrowth);

    void update(UserGrowth userGrowth);
}
