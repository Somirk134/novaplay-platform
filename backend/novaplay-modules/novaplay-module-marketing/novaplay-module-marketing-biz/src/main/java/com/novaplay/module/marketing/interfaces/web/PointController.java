package com.novaplay.module.marketing.interfaces.web;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.marketing.api.MarketingQueryApi;
import com.novaplay.module.marketing.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/point")
public class PointController {
    private final MarketingQueryApi marketingQueryApi;

    @GetMapping
    public Result<PointAccountDTO> account(GetPointAccountQuery query) {
        return Result.success(marketingQueryApi.getPointAccount(query));
    }

    @GetMapping("/record")
    public Result<PageResult<PointRecordDTO>> records(ListPointRecordsQuery query) {
        return Result.success(marketingQueryApi.listPointRecords(query));
    }
}
