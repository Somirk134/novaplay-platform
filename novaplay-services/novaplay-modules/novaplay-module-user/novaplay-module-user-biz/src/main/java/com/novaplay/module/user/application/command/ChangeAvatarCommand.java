package com.novaplay.module.user.application.command;

/**
 * Replace the user's avatar (修改头像).
 */
public record ChangeAvatarCommand(String avatarUrl, Long avatarOssId) {
}
