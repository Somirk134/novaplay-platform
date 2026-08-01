package com.novaplay.module.payment.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.payment.application.assembler.PaymentAssembler;
import com.novaplay.module.payment.application.dto.PaymentDetailDTO;
import com.novaplay.module.payment.application.dto.PaymentListItemDTO;
import com.novaplay.module.payment.application.dto.PaymentSearchResultDTO;
import com.novaplay.module.payment.application.query.PaymentDetailQuery;
import com.novaplay.module.payment.application.query.PaymentSearchQuery;
import com.novaplay.module.payment.application.support.PaymentCacheKeys;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;
import com.novaplay.module.payment.domain.model.Payment;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class PaymentQueryApplicationService {

    private final PaymentRepository paymentRepository;
    private final CacheService cacheService;

    public PaymentDetailDTO getDetail(PaymentDetailQuery query) {
        String cacheKey = PaymentCacheKeys.detail(query.getPaymentId());
        Optional<PaymentDetailDTO> cached = cacheService.get(cacheKey, PaymentDetailDTO.class);
        if (cached.isPresent()) {
            return cached.get();
        }
        Payment payment = paymentRepository.findById(query.getPaymentId())
                .orElseThrow(() -> new BusinessException(PaymentErrorCode.PAYMENT_NOT_FOUND));
        PaymentDetailDTO dto = PaymentAssembler.toDetailDTO(payment);
        cacheService.set(cacheKey, dto, PaymentCacheKeys.DETAIL_TTL);
        return dto;
    }

    public PaymentDetailDTO getByOrderId(Long orderId) {
        String cacheKey = PaymentCacheKeys.order(orderId);
        Optional<PaymentDetailDTO> cached = cacheService.get(cacheKey, PaymentDetailDTO.class);
        if (cached.isPresent()) {
            return cached.get();
        }
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new BusinessException(PaymentErrorCode.PAYMENT_NOT_FOUND));
        PaymentDetailDTO dto = PaymentAssembler.toDetailDTO(payment);
        cacheService.set(cacheKey, dto, PaymentCacheKeys.ORDER_TTL);
        return dto;
    }

    public PaymentSearchResultDTO search(PaymentSearchQuery query) {
        int page = Math.max(0, query.getPage());
        int size = query.getSize() <= 0 ? 20 : query.getSize();
        int offset = page * size;
        long total = paymentRepository.count(query.getUserId(), query.getStatus());
        List<PaymentListItemDTO> items = paymentRepository.search(query.getUserId(), query.getStatus(),
                        offset, size)
                .stream().map(PaymentAssembler::toListItemDTO).toList();
        return PaymentSearchResultDTO.builder().total(total).items(items).build();
    }
}
