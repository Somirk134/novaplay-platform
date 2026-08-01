package com.novaplay.module.payment.infrastructure.gateway;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.order.api.OrderApi;
import com.novaplay.module.order.api.dto.OrderDTO;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;
import com.novaplay.module.payment.domain.gateway.OrderGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("paymentOrderGateway")
@RequiredArgsConstructor
public class OrderGatewayImpl implements OrderGateway {

    private final OrderApi orderApi;

    @Override
    public Optional<OrderDTO> getOrder(Long orderId) {
        return orderApi.getOrder(orderId);
    }

    @Override
    public void assertOrderExists(Long orderId) {
        if (orderApi.getOrder(orderId).isEmpty()) {
            throw new BusinessException(PaymentErrorCode.ORDER_NOT_FOUND);
        }
    }
}
