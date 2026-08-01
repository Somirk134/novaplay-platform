package com.novaplay.module.marketing.interfaces.web;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.marketing.api.MarketingApi;
import com.novaplay.module.marketing.api.MarketingQueryApi;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.application.service.MarketingQueryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/coupon")
public class CouponController {
    private final MarketingApi marketingApi;
    private final MarketingQueryApi marketingQueryApi;
    private final MarketingQueryApplicationService queryApplicationService;

    @GetMapping
    public Result<PageResult<UserCouponDTO>> list(ListUserCouponsQuery query) {
        return Result.success(queryApplicationService.listUserCoupons(query));
    }

    @GetMapping("/{id}")
    public Result<UserCouponDTO> detail(@PathVariable Long id, @RequestParam Long userId) {
        return Result.success(queryApplicationService.getUserCoupon(id, userId));
    }

    @PostMapping("/claim")
    public Result<ClaimCouponResponse> claim(@RequestBody ClaimCouponRequest command) {
        return Result.success(marketingApi.claimCoupon(command));
    }

    @PostMapping("/preview")
    public Result<DiscountPreviewDTO> preview(@RequestBody PreviewCouponDiscountQuery command) {
        return Result.success(marketingQueryApi.previewCouponDiscount(command));
    }
}
