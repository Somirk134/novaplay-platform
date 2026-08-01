package com.novaplay.module.order.interfaces.admin;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.order.application.command.CloseOrderCommand;
import com.novaplay.module.order.application.dto.OrderDetailDTO;
import com.novaplay.module.order.application.dto.OrderSearchResultDTO;
import com.novaplay.module.order.application.query.OrderDetailQuery;
import com.novaplay.module.order.application.query.OrderSearchQuery;
import com.novaplay.module.order.application.service.OrderApplicationService;
import com.novaplay.module.order.application.service.OrderQueryApplicationService;
import com.novaplay.module.order.domain.enums.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/orders")
@RequiredArgsConstructor
public class OrderAdminController {

    private final OrderApplicationService applicationService;
    private final OrderQueryApplicationService queryApplicationService;

    @GetMapping("/{id}")
    public Result<OrderDetailDTO> detail(@PathVariable("id") Long orderId) {
        OrderDetailQuery query = new OrderDetailQuery();
        query.setOrderId(orderId);
        return Result.success(queryApplicationService.getDetail(query));
    }

    @GetMapping("/search")
    public Result<OrderSearchResultDTO> search(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long companionId,
            @RequestParam(required = false) Long studioId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String orderNo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        OrderSearchQuery query = new OrderSearchQuery();
        query.setUserId(userId);
        query.setCompanionId(companionId);
        query.setStudioId(studioId);
        query.setStatus(status == null ? null : OrderStatus.valueOf(status));
        query.setOrderNo(orderNo);
        query.setPage(page);
        query.setSize(size);
        return Result.success(queryApplicationService.search(query));
    }

    @PostMapping("/{id}/close")
    public Result<Void> close(@PathVariable("id") Long orderId, @RequestParam(required = false) String reason) {
        CloseOrderCommand cmd = new CloseOrderCommand();
        cmd.setOrderId(orderId);
        cmd.setReason(reason == null ? "管理员关闭" : reason);
        applicationService.close(cmd);
        return Result.success();
    }
}
