package com.novaplay.module.marketing.interfaces.admin;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.application.service.MarketingQueryApplicationService;
import com.novaplay.module.marketing.application.service.TaskApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/task")
public class AdminTaskController {
    private final TaskApplicationService taskApplicationService;
    private final MarketingQueryApplicationService queryApplicationService;

    @GetMapping
    public Result<PageResult<TaskDTO>> list(ListTasksQuery query) {
        return Result.success(queryApplicationService.listTasks(query));
    }

    @PostMapping
    public Result<Long> create(@RequestBody CreateTaskRequest command) {
        return Result.success(taskApplicationService.create(command));
    }

    @PutMapping
    public Result<Void> update(@RequestBody UpdateTaskRequest command) {
        taskApplicationService.update(command);
        return Result.success();
    }
}
