package com.novaplay.module.order.api;

import com.novaplay.module.order.api.dto.OrderBriefDTO;
import com.novaplay.module.order.api.dto.OrderDTO;

import java.util.List;

/**
 * Published query API of the order domain.
 */
public interface OrderQueryApi {

    OrderDTO getDetail(Long orderId);

    List<OrderBriefDTO> listByUser(Long userId, int limit);

    List<OrderBriefDTO> listByCompanion(Long companionId, int limit);

    List<OrderBriefDTO> listByStudio(Long studioId, int limit);
}
