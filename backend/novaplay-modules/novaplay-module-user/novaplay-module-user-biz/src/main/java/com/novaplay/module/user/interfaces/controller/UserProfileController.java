package com.novaplay.module.user.interfaces.controller;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.user.application.command.ChangeAvatarCommand;
import com.novaplay.module.user.application.command.ChangeLocaleCommand;
import com.novaplay.module.user.application.command.ChangeNicknameCommand;
import com.novaplay.module.user.application.command.UpdateProfileCommand;
import com.novaplay.module.user.application.dto.UserProfileDTO;
import com.novaplay.module.user.application.service.UserProfileApplicationService;
import com.novaplay.module.user.application.support.CurrentUserResolver;
import com.novaplay.module.user.interfaces.request.ChangeAvatarRequest;
import com.novaplay.module.user.interfaces.request.ChangeLocaleRequest;
import com.novaplay.module.user.interfaces.request.ChangeNicknameRequest;
import com.novaplay.module.user.interfaces.request.UpdateProfileRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Personal profile endpoints (查询/修改资料、头像、昵称、语言时区、在线心跳).
 */
@RestController
@RequestMapping("/api/v1/users/me")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileApplicationService profileApplicationService;
    private final CurrentUserResolver currentUserResolver;

    @GetMapping("/profile")
    public Result<UserProfileDTO> getMyProfile() {
        return Result.success(
                profileApplicationService.getMyProfile(currentUserResolver.requireUserId()));
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        profileApplicationService.updateProfile(currentUserResolver.requireUserId(),
                new UpdateProfileCommand(request.getGender(), request.getBirthday(),
                        request.getProvince(), request.getCity(), request.getSignature()));
        return Result.success();
    }

    @PutMapping("/avatar")
    public Result<Void> changeAvatar(@Valid @RequestBody ChangeAvatarRequest request) {
        profileApplicationService.changeAvatar(currentUserResolver.requireUserId(),
                new ChangeAvatarCommand(request.getAvatarUrl(), request.getAvatarOssId()));
        return Result.success();
    }

    @PutMapping("/nickname")
    public Result<Void> changeNickname(@Valid @RequestBody ChangeNicknameRequest request) {
        profileApplicationService.changeNickname(currentUserResolver.requireUserId(),
                new ChangeNicknameCommand(request.getNickname()));
        return Result.success();
    }

    @PutMapping("/locale")
    public Result<Void> changeLocale(@Valid @RequestBody ChangeLocaleRequest request) {
        profileApplicationService.changeLocale(currentUserResolver.requireUserId(),
                new ChangeLocaleCommand(request.getLanguage(), request.getTimezone()));
        return Result.success();
    }

    /**
     * Online heartbeat: refreshes presence + last online time.
     */
    @PostMapping("/heartbeat")
    public Result<Void> heartbeat() {
        profileApplicationService.heartbeat(currentUserResolver.requireUserId());
        return Result.success();
    }
}
