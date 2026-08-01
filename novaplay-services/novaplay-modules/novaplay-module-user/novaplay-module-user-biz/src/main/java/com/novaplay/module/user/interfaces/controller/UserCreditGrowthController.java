package com.novaplay.module.user.interfaces.controller;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.user.application.dto.CreditInfoDTO;
import com.novaplay.module.user.application.dto.GrowthInfoDTO;
import com.novaplay.module.user.application.service.UserCreditApplicationService;
import com.novaplay.module.user.application.service.UserGrowthApplicationService;
import com.novaplay.module.user.application.support.CurrentUserResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Credit & growth read endpoints (信用信息 / 成长信息).
 *
 * <p>Adjust / freeze / gain operations are internal application-layer
 * capabilities driven by other domains and risk control; they are not
 * exposed as user-facing REST endpoints in this phase.
 */
@RestController
@RequestMapping("/api/v1/users/me")
@RequiredArgsConstructor
public class UserCreditGrowthController {

    private final UserCreditApplicationService creditApplicationService;
    private final UserGrowthApplicationService growthApplicationService;
    private final CurrentUserResolver currentUserResolver;

    @GetMapping("/credit")
    public Result<CreditInfoDTO> getCreditInfo() {
        return Result.success(
                creditApplicationService.getCreditInfo(currentUserResolver.requireUserId()));
    }

    @GetMapping("/growth")
    public Result<GrowthInfoDTO> getGrowthInfo() {
        return Result.success(
                growthApplicationService.getGrowthInfo(currentUserResolver.requireUserId()));
    }
}
