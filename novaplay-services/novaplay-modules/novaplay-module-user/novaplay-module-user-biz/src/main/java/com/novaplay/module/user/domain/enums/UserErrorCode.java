package com.novaplay.module.user.domain.enums;

import com.novaplay.common.enums.ErrorCode;

/**
 * User domain error codes (10 02 xx segment).
 */
public enum UserErrorCode implements ErrorCode {

    USER_NOT_FOUND(100201, "用户不存在"),
    USER_BANNED(100202, "用户已被封禁"),
    USER_DEACTIVATED(100203, "用户已注销"),
    PROFILE_NOT_FOUND(100204, "用户资料不存在"),
    NICKNAME_INVALID(100205, "昵称格式不正确"),
    REAL_NAME_ALREADY_VERIFIED(100206, "已完成实名认证"),
    REAL_NAME_APPLY_PENDING(100207, "实名认证审核中，请勿重复提交"),
    REAL_NAME_APPLY_NOT_FOUND(100208, "实名认证申请不存在"),
    REAL_NAME_APPLY_NOT_PENDING(100209, "实名认证申请不在待审核状态"),
    ID_CARD_ALREADY_BOUND(100210, "该身份证已绑定其他账号"),
    CREDIT_SCORE_FROZEN(100211, "信用分已冻结"),
    CREDIT_SCORE_NOT_FROZEN(100212, "信用分未冻结"),
    CANNOT_FOLLOW_SELF(100213, "不能关注自己"),
    ALREADY_FOLLOWED(100214, "已关注该用户"),
    NOT_FOLLOWED(100215, "尚未关注该用户"),
    FOLLOW_BLOCKED(100216, "对方设置了不允许关注"),
    BLOCKED_BY_TARGET(100217, "你已被对方拉黑"),
    CANNOT_BLOCK_SELF(100218, "不能拉黑自己"),
    ALREADY_FAVORITED(100219, "已收藏该陪玩师"),
    FAVORITE_NOT_FOUND(100220, "收藏记录不存在"),
    DEACTIVATE_APPLY_EXISTS(100221, "已有进行中的注销申请"),
    DEACTIVATE_APPLY_NOT_FOUND(100222, "注销申请不存在"),
    DEACTIVATE_APPLY_NOT_CANCELABLE(100223, "当前状态的注销申请不可撤销"),
    DEACTIVATE_COOLING_NOT_ENDED(100224, "注销冷静期未结束"),
    PREFERENCE_NOT_FOUND(100225, "用户偏好设置不存在"),
    HOMEPAGE_PRIVATE(100226, "对方主页不公开"),
    NOT_LOGIN(100227, "登录状态已失效"),
    PAY_PASSWORD_NOT_SET(100228, "尚未设置支付密码"),
    PAY_PASSWORD_ALREADY_SET(100229, "支付密码已设置，请使用修改接口"),
    PAY_PASSWORD_MISMATCH(100230, "支付密码不正确"),
    WITHDRAW_PASSWORD_NOT_SET(100231, "尚未设置提现密码"),
    WITHDRAW_PASSWORD_ALREADY_SET(100232, "提现密码已设置，请使用修改接口"),
    WITHDRAW_PASSWORD_MISMATCH(100233, "提现密码不正确"),
    SECURITY_PASSWORD_INVALID(100234, "安全密码必须为6位数字");

    private final int code;
    private final String message;

    UserErrorCode(int code, String message) {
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
