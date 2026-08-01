package com.novaplay.module.user.domain.enums;

/**
 * Credit score change categories carried by credit change events.
 */
public enum CreditChangeType {

    /** 加分 */
    INCREASE,
    /** 扣分 */
    DECREASE,
    /** 冻结 */
    FREEZE,
    /** 恢复 */
    RESTORE
}
