package com.novaplay.module.marketing.interfaces.admin;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.marketing.api.MarketingApi;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.application.service.CouponApplicationService;
import com.novaplay.module.marketing.application.service.MarketingQueryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/coupon")
public class AdminCouponController {
    private final MarketingApi marketingApi;
    private final CouponApplicationService couponApplicationService;
    private final MarketingQueryApplicationService queryApplicationService;

    @GetMapping("/template")
    public Result<PageResult<CouponTemplateDTO>> listTemplates(ListCouponTemplatesQuery query) {
        return Result.success(queryApplicationService.listCouponTemplates(query));
    }

    @PostMapping("/template")
    public Result<Long> createTemplate(@RequestBody CreateCouponTemplateRequest command) {
        return Result.success(marketingApi.createCouponTemplate(command));
    }

    @PutMapping("/template")
    public Result<Void> updateTemplate(@RequestBody UpdateCouponTemplateRequest command) {
        couponApplicationService.updateTemplate(command);
        return Result.success();
    }

    @GetMapping("/issue")
    public Result<PageResult<CouponIssueDTO>> listIssues(ListCouponIssuesQuery query) {
        return Result.success(queryApplicationService.listCouponIssues(query));
    }

    @PostMapping("/issue")
    public Result<Long> createIssue(@RequestBody CreateCouponIssueRequest command) {
        return Result.success(marketingApi.createCouponIssue(command));
    }
}
