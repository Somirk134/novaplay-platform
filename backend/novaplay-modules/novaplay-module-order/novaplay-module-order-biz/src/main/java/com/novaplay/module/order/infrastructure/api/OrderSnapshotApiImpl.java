package com.novaplay.module.order.infrastructure.api;

import com.novaplay.module.order.api.OrderSnapshotApi;
import com.novaplay.module.order.api.dto.OrderSnapshotDTO;
import com.novaplay.module.order.application.assembler.OrderAssembler;
import com.novaplay.module.order.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderSnapshotApiImpl implements OrderSnapshotApi {

    private final OrderRepository orderRepository;

    @Override
    public Optional<OrderSnapshotDTO> getSnapshot(Long orderId) {
        return orderRepository.findById(orderId)
                .map(order -> OrderAssembler.toSnapshotDTO(order.getSnapshot()));
    }
}
