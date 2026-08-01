package com.novaplay.module.order.interfaces.web;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.order.api.dto.OrderStatisticsDTO;
import com.novaplay.module.order.application.command.*;
import com.novaplay.module.order.application.dto.OrderDetailDTO;
import com.novaplay.module.order.application.dto.OrderListItemDTO;
import com.novaplay.module.order.application.dto.OrderSearchResultDTO;
import com.novaplay.module.order.application.query.*;
import com.novaplay.module.order.application.service.OrderApplicationService;
import com.novaplay.module.order.application.service.OrderQueryApplicationService;
import com.novaplay.module.order.domain.enums.FulfillType;
import com.novaplay.module.order.interfaces.web.request.CancelOrderRequest;
import com.novaplay.module.order.interfaces.web.request.CreateOrderRequest;
import com.novaplay.module.order.interfaces.web.request.RejectOrderRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderApplicationService applicationService;
    private final OrderQueryApplicationService queryApplicationService;

    @PostMapping
    public Result<Long> create(@RequestBody CreateOrderRequest request) {
        CreateOrderCommand cmd = new CreateOrderCommand();
        cmd.setUserId(request.getUserId());
        cmd.setCompanionId(request.getCompanionId());
        cmd.setStudioId(request.getStudioId());
        cmd.setGameId(request.getGameId());
        cmd.setServiceId(request.getServiceId());
        cmd.setFulfillType(request.getFulfillType() == null ? null : FulfillType.valueOf(request.getFulfillType()));
        cmd.setDemandId(request.getDemandId());
        cmd.setPricingType(request.getPricingType());
        cmd.setQuantity(request.getQuantity());
        cmd.setCouponId(request.getCouponId());
        cmd.setDiscountAmount(request.getDiscountAmount());
        cmd.setPointDeductAmount(request.getPointDeductAmount());
        cmd.setUserRemark(request.getUserRemark());
        return Result.success(applicationService.create(cmd));
    }

    @GetMapping("/{id}")
    public Result<OrderDetailDTO> detail(@PathVariable("id") Long orderId) {
        OrderDetailQuery query = new OrderDetailQuery();
        query.setOrderId(orderId);
        return Result.success(queryApplicationService.getDetail(query));
    }

    @GetMapping("/user/{userId}")
    public Result<List<OrderListItemDTO>> listByUser(@PathVariable Long userId,
                                                     @RequestParam(defaultValue = "20") int limit) {
        OrderListByUserQuery query = new OrderListByUserQuery();
        query.setUserId(userId);
        query.setLimit(limit);
        return Result.success(queryApplicationService.listByUser(query));
    }

    @GetMapping("/companion/{companionId}")
    public Result<List<OrderListItemDTO>> listByCompanion(@PathVariable Long companionId,
                                                          @RequestParam(defaultValue = "20") int limit) {
        OrderListByCompanionQuery query = new OrderListByCompanionQuery();
        query.setCompanionId(companionId);
        query.setLimit(limit);
        return Result.success(queryApplicationService.listByCompanion(query));
    }

    @GetMapping("/studio/{studioId}")
    public Result<List<OrderListItemDTO>> listByStudio(@PathVariable Long studioId,
                                                       @RequestParam(defaultValue = "20") int limit) {
        OrderListByStudioQuery query = new OrderListByStudioQuery();
        query.setStudioId(studioId);
        query.setLimit(limit);
        return Result.success(queryApplicationService.listByStudio(query));
    }

    @GetMapping("/statistics/user/{userId}")
    public Result<OrderStatisticsDTO> userStatistics(@PathVariable Long userId) {
        return Result.success(queryApplicationService.getUserStatistics(userId));
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable("id") Long orderId, @RequestBody CancelOrderRequest request) {
        CancelOrderCommand cmd = new CancelOrderCommand();
        cmd.setOrderId(orderId);
        cmd.setOperatorUserId(request.getUserId());
        cmd.setReason(request.getReason());
        applicationService.cancel(cmd);
        return Result.success();
    }

    @PostMapping("/{id}/accept")
    public Result<Void> accept(@PathVariable("id") Long orderId, @RequestParam Long companionId) {
        AcceptOrderCommand cmd = new AcceptOrderCommand();
        cmd.setOrderId(orderId);
        cmd.setCompanionId(companionId);
        applicationService.accept(cmd);
        return Result.success();
    }

    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable("id") Long orderId, @RequestBody RejectOrderRequest request) {
        RejectOrderCommand cmd = new RejectOrderCommand();
        cmd.setOrderId(orderId);
        cmd.setCompanionId(request.getCompanionId());
        cmd.setReason(request.getReason());
        applicationService.reject(cmd);
        return Result.success();
    }

    @PostMapping("/{id}/start")
    public Result<Void> start(@PathVariable("id") Long orderId, @RequestParam Long companionId) {
        StartServiceCommand cmd = new StartServiceCommand();
        cmd.setOrderId(orderId);
        cmd.setCompanionId(companionId);
        applicationService.startService(cmd);
        return Result.success();
    }

    @PostMapping("/{id}/finish")
    public Result<Void> finish(@PathVariable("id") Long orderId, @RequestParam Long companionId) {
        FinishServiceCommand cmd = new FinishServiceCommand();
        cmd.setOrderId(orderId);
        cmd.setCompanionId(companionId);
        applicationService.finishService(cmd);
        return Result.success();
    }

    @PostMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable("id") Long orderId, @RequestParam Long userId) {
        ConfirmOrderCommand cmd = new ConfirmOrderCommand();
        cmd.setOrderId(orderId);
        cmd.setUserId(userId);
        applicationService.confirm(cmd);
        return Result.success();
    }

    @PostMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable("id") Long orderId, @RequestParam Long userId) {
        CompleteOrderCommand cmd = new CompleteOrderCommand();
        cmd.setOrderId(orderId);
        cmd.setUserId(userId);
        applicationService.complete(cmd);
        return Result.success();
    }

    @PostMapping("/{id}/refund")
    public Result<Void> applyRefund(@PathVariable("id") Long orderId, @RequestBody CancelOrderRequest request) {
        ApplyRefundCommand cmd = new ApplyRefundCommand();
        cmd.setOrderId(orderId);
        cmd.setOperatorUserId(request.getUserId());
        cmd.setReason(request.getReason());
        applicationService.applyRefund(cmd);
        return Result.success();
    }
}
