package com.novaplay.module.user.interfaces.controller;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.user.application.command.UpdateNotificationCommand;
import com.novaplay.module.user.application.command.UpdatePrivacyCommand;
import com.novaplay.module.user.application.dto.PreferenceDTO;
import com.novaplay.module.user.application.service.PreferenceApplicationService;
import com.novaplay.module.user.application.support.CurrentUserResolver;
import com.novaplay.module.user.interfaces.request.UpdateNotificationRequest;
import com.novaplay.module.user.interfaces.request.UpdatePrivacyRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Notification & privacy preference endpoints (通知设置 / 隐私设置).
 */
@RestController
@RequestMapping("/api/v1/users/me/preference")
@RequiredArgsConstructor
public class PreferenceController {

    private final PreferenceApplicationService preferenceApplicationService;
    private final CurrentUserResolver currentUserResolver;

    @GetMapping
    public Result<PreferenceDTO> getPreference() {
        return Result.success(
                preferenceApplicationService.getPreference(currentUserResolver.requireUserId()));
    }

    @PutMapping("/notification")
    public Result<PreferenceDTO> updateNotification(
            @Valid @RequestBody UpdateNotificationRequest request) {
        return Result.success(preferenceApplicationService.updateNotification(
                currentUserResolver.requireUserId(),
                new UpdateNotificationCommand(request.getNotifyOrder(), request.getNotifyActivity(),
                        request.getNotifySocial(), request.getDndStartTime(),
                        request.getDndEndTime())));
    }

    @PutMapping("/privacy")
    public Result<PreferenceDTO> updatePrivacy(@Valid @RequestBody UpdatePrivacyRequest request) {
        return Result.success(preferenceApplicationService.updatePrivacy(
                currentUserResolver.requireUserId(),
                new UpdatePrivacyCommand(request.getHomepagePublic(), request.getProfilePublic(),
                        request.getShowOnlineStatus(), request.getAllowSearch(),
                        request.getAllowDirectMessage(), request.getAllowFollow(),
                        request.getAllowInvite())));
    }
}
