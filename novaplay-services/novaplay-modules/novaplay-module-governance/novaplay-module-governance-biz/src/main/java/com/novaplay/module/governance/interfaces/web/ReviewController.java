package com.novaplay.module.governance.interfaces.web;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.governance.api.ReviewApi;
import com.novaplay.module.governance.api.ReviewQueryApi;
import com.novaplay.module.governance.api.ReviewReportApi;
import com.novaplay.module.governance.api.ReviewStatisticsApi;
import com.novaplay.module.governance.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewApi reviewApi;
    private final ReviewQueryApi reviewQueryApi;
    private final ReviewStatisticsApi statisticsApi;
    private final ReviewReportApi reportApi;

    @PostMapping
    public Result<Long> create(@RequestBody CreateReviewRequestDTO request) {
        return Result.success(reviewApi.createReview(request));
    }

    @GetMapping("/{id}")
    public Result<ReviewDetailDTO> detail(@PathVariable("id") Long reviewId,
                                          @RequestParam(required = false) Long viewerId) {
        return Result.success(reviewQueryApi.getReviewById(reviewId, viewerId).orElse(null));
    }

    @GetMapping("/companion/{companionId}")
    public Result<?> listByCompanion(@PathVariable Long companionId,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "20") int size,
                                     @RequestParam(defaultValue = "time") String sort) {
        return Result.success(reviewQueryApi.listByCompanion(companionId, page, size, sort));
    }

    @GetMapping("/studio/{studioId}")
    public Result<?> listByStudio(@PathVariable Long studioId,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "20") int size,
                                  @RequestParam(defaultValue = "time") String sort) {
        return Result.success(reviewQueryApi.listByStudio(studioId, page, size, sort));
    }

    @GetMapping("/user/{userId}")
    public Result<?> listByUser(@PathVariable Long userId,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "20") int size) {
        return Result.success(reviewQueryApi.listByUser(userId, page, size));
    }

    @GetMapping("/order/{orderId}")
    public Result<ReviewDetailDTO> byOrder(@PathVariable Long orderId) {
        return Result.success(reviewQueryApi.getByOrderId(orderId).orElse(null));
    }

    @GetMapping("/check-reviewable")
    public Result<ReviewableDTO> checkReviewable(@RequestParam Long orderId, @RequestParam Long userId) {
        return Result.success(reviewQueryApi.checkReviewable(orderId, userId));
    }

    @GetMapping("/statistics/companion/{companionId}")
    public Result<CompanionReviewStatsDTO> companionStats(@PathVariable Long companionId) {
        return Result.success(statisticsApi.getCompanionStats(companionId));
    }

    @GetMapping("/statistics/studio/{studioId}")
    public Result<StudioReviewStatsDTO> studioStats(@PathVariable Long studioId) {
        return Result.success(statisticsApi.getStudioStats(studioId));
    }

    @PostMapping("/{id}/append")
    public Result<Long> append(@PathVariable("id") Long reviewId, @RequestBody AppendReviewRequestDTO request) {
        request.setReviewId(reviewId);
        return Result.success(reviewApi.appendReview(request));
    }

    @PostMapping("/{id}/reply")
    public Result<Long> reply(@PathVariable("id") Long reviewId, @RequestBody ReplyReviewRequestDTO request) {
        request.setReviewId(reviewId);
        return Result.success(reviewApi.replyReview(request));
    }

    @PostMapping("/{id}/like")
    public Result<Void> like(@PathVariable("id") Long reviewId, @RequestParam Long userId) {
        reviewApi.likeReview(reviewId, userId);
        return Result.success();
    }

    @PostMapping("/{id}/unlike")
    public Result<Void> unlike(@PathVariable("id") Long reviewId, @RequestParam Long userId) {
        reviewApi.unlikeReview(reviewId, userId);
        return Result.success();
    }

    @PostMapping("/{id}/report")
    public Result<Long> report(@PathVariable("id") Long reviewId, @RequestBody ReportReviewRequestDTO request) {
        request.setReviewId(reviewId);
        return Result.success(reportApi.reportReview(request));
    }
}
