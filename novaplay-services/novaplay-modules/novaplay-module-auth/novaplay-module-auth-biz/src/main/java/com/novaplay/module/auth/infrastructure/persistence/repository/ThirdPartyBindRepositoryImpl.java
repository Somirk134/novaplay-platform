package com.novaplay.module.auth.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.auth.domain.enums.ThirdPartyProvider;
import com.novaplay.module.auth.domain.model.ThirdPartyBind;
import com.novaplay.module.auth.domain.repository.ThirdPartyBindRepository;
import com.novaplay.module.auth.infrastructure.persistence.dataobject.AuthThirdPartyBindDO;
import com.novaplay.module.auth.infrastructure.persistence.mapper.AuthThirdPartyBindMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Third-party binding repository backed by auth_third_party_bind.
 */
@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class ThirdPartyBindRepositoryImpl implements ThirdPartyBindRepository {

    private final AuthThirdPartyBindMapper mapper;

    @Override
    public Optional<ThirdPartyBind> findByProviderAndOpenId(ThirdPartyProvider provider, String openId) {
        AuthThirdPartyBindDO found = mapper.selectOne(Wrappers.lambdaQuery(AuthThirdPartyBindDO.class)
                .eq(AuthThirdPartyBindDO::getProvider, provider.name())
                .eq(AuthThirdPartyBindDO::getOpenId, openId)
                .last("LIMIT 1"));
        return Optional.ofNullable(found).map(this::toDomain);
    }

    @Override
    public List<ThirdPartyBind> listByAccountId(Long accountId) {
        return mapper.selectList(Wrappers.lambdaQuery(AuthThirdPartyBindDO.class)
                        .eq(AuthThirdPartyBindDO::getAccountId, accountId))
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void save(ThirdPartyBind bind) {
        AuthThirdPartyBindDO d = new AuthThirdPartyBindDO();
        d.setAccountId(bind.getAccountId());
        d.setProvider(bind.getProvider().name());
        d.setOpenId(bind.getOpenId());
        d.setUnionId(bind.getUnionId());
        d.setNickname(bind.getNickname());
        d.setAvatarUrl(bind.getAvatarUrl());
        mapper.insert(d);
    }

    private ThirdPartyBind toDomain(AuthThirdPartyBindDO d) {
        return ThirdPartyBind.builder()
                .id(d.getId())
                .accountId(d.getAccountId())
                .provider(ThirdPartyProvider.valueOf(d.getProvider()))
                .openId(d.getOpenId())
                .unionId(d.getUnionId())
                .nickname(d.getNickname())
                .avatarUrl(d.getAvatarUrl())
                .build();
    }
}
