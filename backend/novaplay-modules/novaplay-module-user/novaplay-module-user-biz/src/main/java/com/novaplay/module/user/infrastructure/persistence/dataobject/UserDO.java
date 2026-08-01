package com.novaplay.module.user.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * user_user data object (003 §5.2).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_user")
public class UserDO extends BaseEntity {

    private Long accountId;
    private String userNo;
    private String nickname;
    /** NORMAL / BANNED / DEACTIVATED. */
    private String status;
    private Boolean isRealNamed;
    private Boolean isCompanion;
    private Boolean isMember;
    private String memberLevel;
    private Integer userLevel;
    private Integer growthValue;
    private Integer creditScore;
    private String inviteCode;
    private Long inviterUserId;
}
