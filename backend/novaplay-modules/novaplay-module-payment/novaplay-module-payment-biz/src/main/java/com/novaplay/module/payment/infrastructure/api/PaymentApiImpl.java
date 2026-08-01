package com.novaplay.module.payment.infrastructure.api;

import com.novaplay.module.payment.api.PaymentApi;
import com.novaplay.module.payment.api.dto.CreatePaymentRequest;
import com.novaplay.module.payment.api.dto.PaymentDTO;
import com.novaplay.module.payment.application.assembler.PaymentAssembler;
import com.novaplay.module.payment.application.command.ClosePaymentCommand;
import com.novaplay.module.payment.application.command.CreatePaymentCommand;
import com.novaplay.module.payment.application.service.PaymentApplicationService;
import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.enums.PayScene;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class PaymentApiImpl implements PaymentApi {

    private final PaymentApplicationService applicationService;
    private final PaymentRepository paymentRepository;

    @Override
    public String createPayment(CreatePaymentRequest request) {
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
        return applicationService.createPayment(cmd);
    }

    @Override
    public void closePayment(Long orderId) {
        ClosePaymentCommand cmd = new ClosePaymentCommand();
        cmd.setOrderId(orderId);
        cmd.setReason("订单关闭");
        applicationService.closePayment(cmd);
    }

    @Override
    public Optional<PaymentDTO> getByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId).map(PaymentAssembler::toApiDTO);
    }
}
