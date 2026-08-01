package com.novaplay.module.payment.interfaces.admin;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.payment.application.command.ClosePaymentCommand;
import com.novaplay.module.payment.application.dto.PaymentDetailDTO;
import com.novaplay.module.payment.application.dto.PaymentSearchResultDTO;
import com.novaplay.module.payment.application.query.PaymentDetailQuery;
import com.novaplay.module.payment.application.query.PaymentSearchQuery;
import com.novaplay.module.payment.application.service.PaymentApplicationService;
import com.novaplay.module.payment.application.service.PaymentQueryApplicationService;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/payments")
@RequiredArgsConstructor
@Profile("!standalone")
public class PaymentAdminController {

    private final PaymentApplicationService applicationService;
    private final PaymentQueryApplicationService queryApplicationService;

    @GetMapping("/{id}")
    public Result<PaymentDetailDTO> detail(@PathVariable("id") Long paymentId) {
        PaymentDetailQuery query = new PaymentDetailQuery();
        query.setPaymentId(paymentId);
        return Result.success(queryApplicationService.getDetail(query));
    }

    @GetMapping("/search")
    public Result<PaymentSearchResultDTO> search(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String paymentNo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PaymentSearchQuery query = new PaymentSearchQuery();
        query.setUserId(userId);
        query.setStatus(status);
        query.setPaymentNo(paymentNo);
        query.setPage(page);
        query.setSize(size);
        return Result.success(queryApplicationService.search(query));
    }

    @PostMapping("/order/{orderId}/close")
    public Result<Void> close(@PathVariable Long orderId, @RequestParam(required = false) String reason) {
        ClosePaymentCommand cmd = new ClosePaymentCommand();
        cmd.setOrderId(orderId);
        cmd.setReason(reason == null ? "管理员关闭" : reason);
        applicationService.closePayment(cmd);
        return Result.success();
    }
}
