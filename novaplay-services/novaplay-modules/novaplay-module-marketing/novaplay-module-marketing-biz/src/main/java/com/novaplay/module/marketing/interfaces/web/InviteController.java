package com.novaplay.module.marketing.interfaces.web;

import com.novaplay.common.pojo.PageResult;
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
@RequestMapping("/api/v1/invite")
public class InviteController {
    private final MarketingApi marketingApi;
    private final MarketingQueryApi marketingQueryApi;

    @PostMapping
    public Result<Long> create(@RequestBody RecordInviteRequest command) {
        return Result.success(marketingApi.recordInvite(command));
    }

    @GetMapping("/record")
    public Result<PageResult<InviteRecordDTO>> records(ListInviteRecordsQuery query) {
        return Result.success(marketingQueryApi.listInviteRecords(query));
    }
}
