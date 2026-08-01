package com.novaplay.module.studio.domain.enums;

import com.novaplay.common.enums.ErrorCode;

public enum StudioErrorCode implements ErrorCode {
    STUDIO_NOT_FOUND(100501, "工作室不存在"),
    STUDIO_ALREADY_EXISTS(100502, "用户已有工作室"),
    INVALID_STUDIO_STATUS(100503, "工作室状态不允许该操作"),
    APPLY_NOT_FOUND(100504, "申请不存在"),
    APPLY_NOT_PENDING(100505, "申请不在待审核状态"),
    APPLY_ALREADY_EXISTS(100506, "已有进行中的申请"),
    MEMBER_NOT_FOUND(100507, "成员不存在"),
    MEMBER_ALREADY_EXISTS(100508, "成员已存在"),
    INVALID_MEMBER_STATUS(100509, "成员状态不允许该操作"),
    INVALID_MEMBER_ROLE(100510, "成员角色不允许该操作"),
    COMPANION_NOT_CERTIFIED(100511, "陪玩师未认证"),
    COMPANION_NOT_FOUND(100512, "陪玩师不存在"),
    USER_NOT_ACTIVE(100513, "用户状态异常"),
    USER_NOT_REAL_NAMED(100514, "用户未完成实名认证"),
    SHARE_RULE_NOT_FOUND(100515, "分成规则不存在"),
    DISPATCH_NOT_FOUND(100516, "派单记录不存在"),
    LEVEL_CONFIG_NOT_FOUND(100517, "等级配置不存在"),
    PERMISSION_NOT_FOUND(100518, "权限配置不存在");

    private final int code;
    private final String message;

    StudioErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
