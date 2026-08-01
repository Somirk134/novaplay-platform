package com.novaplay.module.payment.infrastructure.api;

import com.novaplay.module.payment.api.PaymentQueryApi;
import com.novaplay.module.payment.api.dto.PaymentDTO;
import com.novaplay.module.payment.api.dto.RefundDTO;
import com.novaplay.module.payment.application.assembler.PaymentAssembler;
import com.novaplay.module.payment.application.assembler.RefundAssembler;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import com.novaplay.module.payment.domain.repository.RefundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class PaymentQueryApiImpl implements PaymentQueryApi {

    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;

    @Override
    public Optional<PaymentDTO> getPayment(Long paymentId) {
        return paymentRepository.findById(paymentId).map(PaymentAssembler::toApiDTO);
    }

    @Override
    public Optional<PaymentDTO> getPaymentByNo(String paymentNo) {
        return paymentRepository.findByPaymentNo(paymentNo).map(PaymentAssembler::toApiDTO);
    }

    @Override
    public Optional<RefundDTO> getRefund(Long refundId) {
        return refundRepository.findById(refundId).map(RefundAssembler::toApiDTO);
    }

    @Override
    public Optional<RefundDTO> getRefundByNo(String refundNo) {
        return refundRepository.findByRefundNo(refundNo).map(RefundAssembler::toApiDTO);
    }
}
