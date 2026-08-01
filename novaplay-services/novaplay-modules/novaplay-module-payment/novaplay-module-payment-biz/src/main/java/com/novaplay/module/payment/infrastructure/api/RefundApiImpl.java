package com.novaplay.module.payment.infrastructure.api;

import com.novaplay.module.payment.api.RefundApi;
import com.novaplay.module.payment.api.dto.ApplyRefundRequest;
import com.novaplay.module.payment.api.dto.RefundDTO;
import com.novaplay.module.payment.application.assembler.RefundAssembler;
import com.novaplay.module.payment.application.command.ApplyRefundCommand;
import com.novaplay.module.payment.application.service.RefundApplicationService;
import com.novaplay.module.payment.domain.enums.RefundType;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import com.novaplay.module.payment.domain.repository.RefundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class RefundApiImpl implements RefundApi {

    private final RefundApplicationService refundApplicationService;
    private final RefundRepository refundRepository;

    @Override
    public String applyRefund(ApplyRefundRequest request) {
        ApplyRefundCommand cmd = new ApplyRefundCommand();
        cmd.setOrderId(request.getOrderId());
        cmd.setRefundAmount(request.getRefundAmount());
        cmd.setRefundType(request.getRefundType() == null ? null : RefundType.valueOf(request.getRefundType()));
        cmd.setRefundReason(request.getRefundReason());
        cmd.setIdempotentKey(request.getIdempotentKey());
        return refundApplicationService.applyRefund(cmd);
    }

    @Override
    public Optional<RefundDTO> getByOrderId(Long orderId) {
        return refundRepository.findByOrderId(orderId).map(RefundAssembler::toApiDTO);
    }
}
