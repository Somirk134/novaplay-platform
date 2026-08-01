package com.novaplay.module.marketing.interfaces.web;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.marketing.api.MarketingApi;
import com.novaplay.module.marketing.api.MarketingQueryApi;
import com.novaplay.module.marketing.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/checkin")
public class CheckInController {
    private final MarketingApi marketingApi;
    private final MarketingQueryApi marketingQueryApi;

    @PostMapping
    public Result<CheckInResponse> checkIn(@RequestBody CheckInRequest command) {
        return Result.success(marketingApi.recordCheckIn(command));
    }

    @GetMapping("/status")
    public Result<CheckInStatusDTO> status(GetCheckInStatusQuery query) {
        return Result.success(marketingQueryApi.getCheckInStatus(query));
    }
}
