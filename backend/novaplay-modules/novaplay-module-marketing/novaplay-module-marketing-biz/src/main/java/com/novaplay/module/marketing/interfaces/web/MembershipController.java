package com.novaplay.module.marketing.interfaces.web;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.marketing.api.MarketingApi;
import com.novaplay.module.marketing.api.MarketingQueryApi;
import com.novaplay.module.marketing.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/membership")
public class MembershipController {
    private final MarketingApi marketingApi;
    private final MarketingQueryApi marketingQueryApi;

    @GetMapping
    public Result<MembershipDTO> current(GetUserMembershipQuery query) {
        return Result.success(marketingQueryApi.getUserMembership(query));
    }

    @GetMapping("/levels")
    public Result<List<MembershipLevelDTO>> levels() {
        return Result.success(marketingQueryApi.listMembershipLevels());
    }

    @PostMapping("/subscribe")
    public Result<Long> subscribe(@RequestBody GrantMembershipRequest command) {
        return Result.success(marketingApi.grantMembership(command));
    }
}
