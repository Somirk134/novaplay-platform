package com.novaplay.module.user.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Published user snapshot exposed to other domains.
 *
 * <p>Only non-sensitive public attributes are published; real-name data
 * never leaves the user domain.
 */
@Data
public class UserDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long userId;
    private Long accountId;
    private String userNo;
    private String nickname;
    /** NORMAL / BANNED / DEACTIVATED */
    private String status;
    private boolean realNamed;
    private boolean companion;
    private boolean member;
    private Integer userLevel;
    private Integer growthValue;
    private Integer creditScore;
    private String avatarUrl;
}
