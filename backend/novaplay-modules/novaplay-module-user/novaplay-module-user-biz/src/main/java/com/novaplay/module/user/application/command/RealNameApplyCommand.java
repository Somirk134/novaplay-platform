package com.novaplay.module.user.application.command;

/**
 * Submit a real-name verification apply (实名认证申请).
 */
public record RealNameApplyCommand(String realName, String idCardNo) {
}
