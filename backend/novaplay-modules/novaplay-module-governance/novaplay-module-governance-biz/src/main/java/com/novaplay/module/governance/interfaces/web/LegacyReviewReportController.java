package com.novaplay.module.governance.interfaces.web;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.governance.api.ReviewReportApi;
import com.novaplay.module.governance.api.dto.ReportReviewRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Freeze §23.6.2 compatible path: POST /api/v1/review/report
 * Delegates to ReviewReportApi Adapter → ReportApi.
 */
@RestController
@RequestMapping("/api/v1/review")
@RequiredArgsConstructor
public class LegacyReviewReportController {

    private final ReviewReportApi reportApi;

    @PostMapping("/report")
    public Result<Long> report(@RequestBody ReportReviewRequestDTO request) {
        return Result.success(reportApi.reportReview(request));
    }
}
