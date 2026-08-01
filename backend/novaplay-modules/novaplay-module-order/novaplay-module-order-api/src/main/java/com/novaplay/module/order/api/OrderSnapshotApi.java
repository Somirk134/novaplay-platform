package com.novaplay.module.order.api;

import com.novaplay.module.order.api.dto.OrderSnapshotDTO;

import java.util.Optional;

/**
 * Published snapshot API of the order domain.
 */
public interface OrderSnapshotApi {

    Optional<OrderSnapshotDTO> getSnapshot(Long orderId);
}
