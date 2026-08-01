package com.novaplay.module.marketing.interfaces.admin;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.marketing.api.dto.InviteRecordDTO;
import com.novaplay.module.marketing.api.dto.ListInviteRecordsQuery;
import com.novaplay.module.marketing.application.service.MarketingQueryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/invite")
public class AdminInviteController {
    private final MarketingQueryApplicationService queryApplicationService;

    @GetMapping("/record")
    public Result<PageResult<InviteRecordDTO>> records(ListInviteRecordsQuery query) {
        return Result.success(queryApplicationService.listInviteRecords(query));
    }
}
