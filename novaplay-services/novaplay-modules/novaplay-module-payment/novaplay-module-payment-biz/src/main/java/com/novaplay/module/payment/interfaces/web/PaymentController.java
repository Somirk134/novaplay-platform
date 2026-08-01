package com.novaplay.module.payment.interfaces.web;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.payment.application.command.ApplyRefundCommand;
import com.novaplay.module.payment.application.command.ClosePaymentCommand;
import com.novaplay.module.payment.application.command.CreatePaymentCommand;
import com.novaplay.module.payment.application.command.InitiatePayCommand;
import com.novaplay.module.payment.application.dto.ChannelPayResultDTO;
import com.novaplay.module.payment.application.dto.PaymentDetailDTO;
import com.novaplay.module.payment.application.query.PaymentDetailQuery;
import com.novaplay.module.payment.application.service.PaymentApplicationService;
import com.novaplay.module.payment.application.service.PaymentQueryApplicationService;
import com.novaplay.module.payment.application.service.RefundApplicationService;
import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.enums.PayScene;
import com.novaplay.module.payment.domain.enums.RefundType;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import com.novaplay.module.payment.interfaces.web.request.ApplyRefundRequest;
import com.novaplay.module.payment.interfaces.web.request.CreatePaymentRequest;
import com.novaplay.module.payment.interfaces.web.request.InitiatePayRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Profile("!standalone")
public class PaymentController {

    private final PaymentApplicationService applicationService;
    private final PaymentQueryApplicationService queryApplicationService;
    private final RefundApplicationService refundApplicationService;

    @PostMapping
    public Result<String> create(@RequestBody CreatePaymentRequest request) {
        CreatePaymentCommand cmd = new CreatePaymentCommand();
        cmd.setOrderId(request.getOrderId());
        cmd.setOrderNo(request.getOrderNo());
        cmd.setUserId(request.getUserId());
        cmd.setTotalAmount(request.getTotalAmount());
        cmd.setPayAmount(request.getPayAmount());
        cmd.setDiscountAmount(request.getDiscountAmount());
        cmd.setBalanceAmount(request.getBalanceAmount());
        cmd.setThirdAmount(request.getThirdAmount());
        cmd.setPayChannel(request.getPayChannel() == null ? null : PayChannel.valueOf(request.getPayChannel()));
        cmd.setPayScene(request.getPayScene() == null ? null : PayScene.valueOf(request.getPayScene()));
        cmd.setIdempotentKey(request.getIdempotentKey());
        return Result.success(applicationService.createPayment(cmd));
    }

    @GetMapping("/{id}")
    public Result<PaymentDetailDTO> detail(@PathVariable("id") Long paymentId) {
        PaymentDetailQuery query = new PaymentDetailQuery();
        query.setPaymentId(paymentId);
        return Result.success(queryApplicationService.getDetail(query));
    }

    @GetMapping("/order/{orderId}")
    public Result<PaymentDetailDTO> detailByOrder(@PathVariable Long orderId) {
        return Result.success(queryApplicationService.getByOrderId(orderId));
    }

    @PostMapping("/{id}/pay")
    public Result<ChannelPayResultDTO> initiatePay(@PathVariable("id") Long paymentId,
                                                   @RequestBody InitiatePayRequest request) {
        InitiatePayCommand cmd = new InitiatePayCommand();
        cmd.setPaymentId(paymentId);
        cmd.setUserId(request.getUserId());
        cmd.setPayScene(request.getPayScene() == null ? null : PayScene.valueOf(request.getPayScene()));
        return Result.success(applicationService.initiatePay(cmd));
    }

    @PostMapping("/order/{orderId}/close")
    public Result<Void> close(@PathVariable Long orderId, @RequestParam(required = false) String reason) {
        ClosePaymentCommand cmd = new ClosePaymentCommand();
        cmd.setOrderId(orderId);
        cmd.setReason(reason == null ? "用户关闭" : reason);
        applicationService.closePayment(cmd);
        return Result.success();
    }

    @PostMapping("/order/{orderId}/refund")
    public Result<String> applyRefund(@PathVariable Long orderId, @RequestBody ApplyRefundRequest request) {
        ApplyRefundCommand cmd = new ApplyRefundCommand();
        cmd.setOrderId(orderId);
        cmd.setRefundAmount(request.getRefundAmount());
        cmd.setRefundType(request.getRefundType() == null ? null : RefundType.valueOf(request.getRefundType()));
        cmd.setRefundReason(request.getRefundReason());
        cmd.setIdempotentKey(request.getIdempotentKey());
        return Result.success(refundApplicationService.applyRefund(cmd));
    }
}
