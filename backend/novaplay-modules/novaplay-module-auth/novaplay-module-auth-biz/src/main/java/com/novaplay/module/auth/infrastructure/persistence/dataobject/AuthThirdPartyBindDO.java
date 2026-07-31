package com.novaplay.module.auth.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * auth_third_party_bind data object (003 §5.1.3).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("auth_third_party_bind")
public class AuthThirdPartyBindDO extends BaseEntity {

    private Long accountId;
    /** WECHAT / QQ / APPLE (003 enum). */
    private String provider;
    private String openId;
    private String unionId;
    private String nickname;
    private String avatarUrl;
}
