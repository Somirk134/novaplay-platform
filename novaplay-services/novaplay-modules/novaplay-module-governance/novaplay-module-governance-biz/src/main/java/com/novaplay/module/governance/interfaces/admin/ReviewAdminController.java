package com.novaplay.module.governance.interfaces.admin;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.governance.api.ReviewApi;
import com.novaplay.module.governance.api.ReviewQueryApi;
import com.novaplay.module.governance.api.ReviewReportApi;
import com.novaplay.module.governance.api.dto.ReviewDetailDTO;
import com.novaplay.module.governance.api.dto.ReportStatusDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/reviews")
@RequiredArgsConstructor
public class ReviewAdminController {

    private final ReviewApi reviewApi;
    private final ReviewQueryApi reviewQueryApi;
    private final ReviewReportApi reportApi;

    @GetMapping("/{id}")
    public Result<ReviewDetailDTO> detail(@PathVariable("id") Long reviewId) {
        return Result.success(reviewQueryApi.getReviewById(reviewId, null).orElse(null));
    }

    @PostMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable("id") Long reviewId, @RequestParam Long auditorId) {
        reviewApi.approveReview(reviewId, auditorId);
        return Result.success();
    }

    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable("id") Long reviewId,
                               @RequestParam Long auditorId,
                               @RequestParam(required = false) String reason) {
        reviewApi.rejectReview(reviewId, auditorId, reason);
        return Result.success();
    }

    @PostMapping("/{id}/hide")
    public Result<Void> hide(@PathVariable("id") Long reviewId,
                             @RequestParam Long operatorId,
                             @RequestParam(required = false) String reason) {
        reviewApi.hideReview(reviewId, operatorId, reason);
        return Result.success();
    }

    @PostMapping("/{id}/restore")
    public Result<Void> restore(@PathVariable("id") Long reviewId, @RequestParam Long operatorId) {
        reviewApi.restoreReview(reviewId, operatorId);
        return Result.success();
    }

    @PostMapping("/{id}/delete")
    public Result<Void> delete(@PathVariable("id") Long reviewId,
                               @RequestParam Long operatorId,
                               @RequestParam(required = false) String reason) {
        reviewApi.deleteReview(reviewId, operatorId, reason);
        return Result.success();
    }

    @GetMapping("/reports/{reportId}")
    public Result<ReportStatusDTO> reportStatus(@PathVariable Long reportId) {
        return Result.success(reportApi.getReportStatus(reportId).orElse(null));
    }
}
