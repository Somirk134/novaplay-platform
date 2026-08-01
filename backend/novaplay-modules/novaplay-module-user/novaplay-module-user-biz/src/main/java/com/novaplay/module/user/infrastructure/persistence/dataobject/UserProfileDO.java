package com.novaplay.module.user.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * user_profile data object (003 §5.2), 1:1 with user_user.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_profile")
public class UserProfileDO extends BaseEntity {

    private Long userId;
    private String avatarUrl;
    private Long avatarOssId;
    /** 0 unknown / 1 male / 2 female. */
    private Integer gender;
    private LocalDate birthday;
    private String signature;
    private String province;
    private String city;
    private String language;
    private String timezone;
}
