package com.novaplay.module.user.interfaces.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Replace the whole privacy settings block; every switch must be
 * submitted explicitly to avoid accidental resets.
 */
@Data
public class UpdatePrivacyRequest {

    @NotNull(message = "主页公开开关不能为空")
    private Boolean homepagePublic;

    @NotNull(message = "资料公开开关不能为空")
    private Boolean profilePublic;

    @NotNull(message = "在线状态开关不能为空")
    private Boolean showOnlineStatus;

    @NotNull(message = "允许搜索开关不能为空")
    private Boolean allowSearch;

    @NotNull(message = "允许私信开关不能为空")
    private Boolean allowDirectMessage;

    @NotNull(message = "允许关注开关不能为空")
    private Boolean allowFollow;

    @NotNull(message = "允许邀请开关不能为空")
    private Boolean allowInvite;
}
