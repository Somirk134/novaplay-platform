package com.novaplay.module.payment.infrastructure.api;

import com.novaplay.module.payment.api.PaymentNotifyApi;
import com.novaplay.module.payment.api.dto.PaymentNotifyRequest;
import com.novaplay.module.payment.application.command.HandlePaymentNotifyCommand;
import com.novaplay.module.payment.application.service.PaymentNotifyApplicationService;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class PaymentNotifyApiImpl implements PaymentNotifyApi {

    private final PaymentNotifyApplicationService notifyApplicationService;

    @Override
    public String handlePaymentNotify(PaymentNotifyRequest request) {
        HandlePaymentNotifyCommand cmd = new HandlePaymentNotifyCommand();
        cmd.setChannel(request.getChannel());
        cmd.setPaymentNo(request.getPaymentNo());
        cmd.setChannelTradeNo(request.getChannelTradeNo());
        cmd.setNotifyBody(request.getNotifyBody());
        cmd.setSignature(request.getSignature());
        cmd.setRefundNotify(false);
        return notifyApplicationService.handlePaymentNotify(cmd);
    }

    @Override
    public String handleRefundNotify(PaymentNotifyRequest request) {
        HandlePaymentNotifyCommand cmd = new HandlePaymentNotifyCommand();
        cmd.setChannel(request.getChannel());
        cmd.setPaymentNo(request.getPaymentNo());
        cmd.setChannelTradeNo(request.getChannelTradeNo());
        cmd.setNotifyBody(request.getNotifyBody());
        cmd.setSignature(request.getSignature());
        cmd.setRefundNotify(true);
        return notifyApplicationService.handlePaymentNotify(cmd);
    }
}
