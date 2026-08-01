package com.novaplay.module.order.infrastructure.api;

import com.novaplay.module.order.api.OrderApi;
import com.novaplay.module.order.api.dto.OrderDTO;
import com.novaplay.module.order.application.assembler.OrderAssembler;
import com.novaplay.module.order.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderApiImpl implements OrderApi {

    private final OrderRepository orderRepository;

    @Override
    public Optional<OrderDTO> getOrder(Long orderId) {
        return orderRepository.findById(orderId).map(OrderAssembler::toApiDTO);
    }

    @Override
    public Optional<OrderDTO> getOrderByNo(String orderNo) {
        return orderRepository.findByOrderNo(orderNo).map(OrderAssembler::toApiDTO);
    }

    @Override
    public boolean existsActiveOrder(Long userId, Long companionId) {
        return orderRepository.existsActiveOrder(userId, companionId);
    }
}
