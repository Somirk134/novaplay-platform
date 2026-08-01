package com.novaplay.module.marketing.interfaces.admin;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.application.service.MarketingQueryApplicationService;
import com.novaplay.module.marketing.application.service.MembershipApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/membership")
public class AdminMembershipController {
    private final MembershipApplicationService membershipApplicationService;
    private final MarketingQueryApplicationService queryApplicationService;

    @GetMapping("/level")
    public Result<List<MembershipLevelDTO>> listLevels() {
        return Result.success(queryApplicationService.listMembershipLevels());
    }

    @PostMapping("/level")
    public Result<Void> createLevel(@RequestBody CreateMembershipLevelRequest command) {
        membershipApplicationService.createLevel(command);
        return Result.success();
    }

    @PutMapping("/level")
    public Result<Void> updateLevel(@RequestBody UpdateMembershipLevelRequest command) {
        membershipApplicationService.updateLevel(command);
        return Result.success();
    }

    @GetMapping
    public Result<PageResult<MembershipDTO>> listMemberships(ListMembershipsQuery query) {
        return Result.success(queryApplicationService.listMemberships(query));
    }
}
