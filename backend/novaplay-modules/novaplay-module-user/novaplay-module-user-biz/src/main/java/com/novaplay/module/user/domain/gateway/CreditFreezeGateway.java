package com.novaplay.module.user.domain.gateway;

/**
 * Credit freeze flag store port (信用冻结/恢复).
 *
 * <p>user_user carries no freeze column and the schema is frozen, so the
 * flag lives in Redis - see the Design Gap Report.
 */
public interface CreditFreezeGateway {

    void freeze(Long userId, String reason);

    void unfreeze(Long userId);

    boolean isFrozen(Long userId);
}
