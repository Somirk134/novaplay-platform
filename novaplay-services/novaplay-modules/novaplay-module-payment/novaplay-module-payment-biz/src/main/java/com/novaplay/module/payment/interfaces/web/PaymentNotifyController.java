package com.novaplay.module.payment.interfaces.web;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.payment.application.command.HandlePaymentNotifyCommand;
import com.novaplay.module.payment.application.service.PaymentNotifyApplicationService;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import com.novaplay.module.payment.interfaces.web.request.PaymentNotifyRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments/notify")
@RequiredArgsConstructor
@Profile("!standalone")
public class PaymentNotifyController {

    private final PaymentNotifyApplicationService notifyApplicationService;

    @PostMapping("/{channel}")
    public Result<String> paymentNotify(@PathVariable String channel,
                                        @RequestBody PaymentNotifyRequest request) {
        HandlePaymentNotifyCommand cmd = new HandlePaymentNotifyCommand();
        cmd.setChannel(channel.toUpperCase());
        cmd.setPaymentNo(request.getPaymentNo());
        cmd.setChannelTradeNo(request.getChannelTradeNo());
        cmd.setNotifyBody(request.getNotifyBody());
        cmd.setSignature(request.getSignature());
        cmd.setRefundNotify(false);
        return Result.success(notifyApplicationService.handlePaymentNotify(cmd));
    }

    @PostMapping("/{channel}/refund")
    public Result<String> refundNotify(@PathVariable String channel,
                                       @RequestBody PaymentNotifyRequest request) {
        HandlePaymentNotifyCommand cmd = new HandlePaymentNotifyCommand();
        cmd.setChannel(channel.toUpperCase());
        cmd.setPaymentNo(request.getPaymentNo());
        cmd.setChannelTradeNo(request.getChannelTradeNo());
        cmd.setNotifyBody(request.getNotifyBody());
        cmd.setSignature(request.getSignature());
        cmd.setRefundNotify(true);
        return Result.success(notifyApplicationService.handlePaymentNotify(cmd));
    }
}
