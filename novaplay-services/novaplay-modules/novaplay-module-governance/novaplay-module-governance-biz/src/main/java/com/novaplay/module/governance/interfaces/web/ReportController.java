package com.novaplay.module.governance.interfaces.web;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.governance.api.ReportApi;
import com.novaplay.module.governance.api.dto.CreateReportRequest;
import com.novaplay.module.governance.api.dto.CreateReportResponse;
import com.novaplay.module.governance.api.dto.ReportDetailDTO;
import com.novaplay.module.governance.api.dto.ReportStatisticsDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportApi reportApi;

    @PostMapping
    public Result<CreateReportResponse> create(@RequestBody CreateReportRequest request) {
        return Result.success(reportApi.createReport(request));
    }

    @GetMapping("/{id}")
    public Result<ReportDetailDTO> detail(@PathVariable("id") Long reportId) {
        return Result.success(reportApi.queryReport(reportId).orElse(null));
    }

    @DeleteMapping("/{id}")
    public Result<Void> cancel(@PathVariable("id") Long reportId, @RequestParam Long reporterId) {
        reportApi.cancelReport(reportId, reporterId);
        return Result.success();
    }

    @GetMapping("/statistics")
    public Result<ReportStatisticsDTO> statistics(@RequestParam String targetType,
                                                  @RequestParam Long targetId) {
        return Result.success(reportApi.queryReportStatistics(targetType, targetId));
    }
}
