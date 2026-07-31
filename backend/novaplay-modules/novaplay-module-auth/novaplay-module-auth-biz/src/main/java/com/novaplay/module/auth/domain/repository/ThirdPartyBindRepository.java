package com.novaplay.module.auth.domain.repository;

import com.novaplay.module.auth.domain.enums.ThirdPartyProvider;
import com.novaplay.module.auth.domain.model.ThirdPartyBind;

import java.util.List;
import java.util.Optional;

/**
 * Third-party binding repository (auth_third_party_bind). Reserved for
 * third-party login enablement.
 */
public interface ThirdPartyBindRepository {

    Optional<ThirdPartyBind> findByProviderAndOpenId(ThirdPartyProvider provider, String openId);

    List<ThirdPartyBind> listByAccountId(Long accountId);

    void save(ThirdPartyBind bind);
}
