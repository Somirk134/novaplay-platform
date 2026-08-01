package com.novaplay.module.marketing.interfaces.web;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.application.service.MarketingQueryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/task")
public class TaskController {
    private final MarketingQueryApplicationService queryApplicationService;

    @GetMapping
    public Result<PageResult<TaskDTO>> list(ListTasksQuery query) {
        return Result.success(queryApplicationService.listTasks(query));
    }

    @GetMapping("/record")
    public Result<PageResult<TaskRecordDTO>> records(ListUserTaskRecordsQuery query) {
        return Result.success(queryApplicationService.listUserTaskRecords(query));
    }
}
