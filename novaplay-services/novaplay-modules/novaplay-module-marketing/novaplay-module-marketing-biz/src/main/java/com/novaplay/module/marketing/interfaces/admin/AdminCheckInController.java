package com.novaplay.module.marketing.interfaces.admin;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.marketing.api.dto.CheckInRecordDTO;
import com.novaplay.module.marketing.api.dto.ListCheckInRecordsQuery;
import com.novaplay.module.marketing.application.service.MarketingQueryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/checkin")
public class AdminCheckInController {
    private final MarketingQueryApplicationService queryApplicationService;

    @GetMapping("/record")
    public Result<PageResult<CheckInRecordDTO>> records(ListCheckInRecordsQuery query) {
        return Result.success(queryApplicationService.listCheckInRecords(query));
    }
}
