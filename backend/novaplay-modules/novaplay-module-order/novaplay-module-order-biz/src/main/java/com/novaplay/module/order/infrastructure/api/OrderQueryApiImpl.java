package com.novaplay.module.order.infrastructure.api;

import com.novaplay.module.order.api.OrderQueryApi;
import com.novaplay.module.order.api.dto.OrderBriefDTO;
import com.novaplay.module.order.api.dto.OrderDTO;
import com.novaplay.module.order.application.assembler.OrderAssembler;
import com.novaplay.module.order.application.dto.OrderDetailDTO;
import com.novaplay.module.order.application.query.OrderDetailQuery;
import com.novaplay.module.order.application.query.OrderListByCompanionQuery;
import com.novaplay.module.order.application.query.OrderListByStudioQuery;
import com.novaplay.module.order.application.query.OrderListByUserQuery;
import com.novaplay.module.order.application.service.OrderQueryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderQueryApiImpl implements OrderQueryApi {

    private final OrderQueryApplicationService queryApplicationService;

    @Override
    public OrderDTO getDetail(Long orderId) {
        OrderDetailQuery query = new OrderDetailQuery();
        query.setOrderId(orderId);
        OrderDetailDTO detail = queryApplicationService.getDetail(query);
        OrderDTO dto = new OrderDTO();
        dto.setOrderId(detail.getOrderId());
        dto.setOrderNo(detail.getOrderNo());
        dto.setUserId(detail.getUserId());
        dto.setCompanionId(detail.getCompanionId());
        dto.setStudioId(detail.getStudioId());
        dto.setGameId(detail.getGameId());
        dto.setServiceId(detail.getServiceId());
        dto.setFulfillType(detail.getFulfillType());
        dto.setStatus(detail.getStatus());
        dto.setPricingType(detail.getPricingType());
        dto.setQuantity(detail.getQuantity());
        dto.setUnitPrice(detail.getUnitPrice());
        dto.setTotalAmount(detail.getTotalAmount());
        dto.setDiscountAmount(detail.getDiscountAmount());
        dto.setPayAmount(detail.getPayAmount());
        dto.setPlatformFee(detail.getPlatformFee());
        dto.setPaidAt(detail.getPaidAt());
        dto.setAcceptedAt(detail.getAcceptedAt());
        dto.setServiceStartAt(detail.getServiceStartAt());
        dto.setServiceEndAt(detail.getServiceEndAt());
        dto.setCompletedAt(detail.getCompletedAt());
        dto.setCancelledAt(detail.getCancelledAt());
        dto.setSnapshot(detail.getSnapshot());
        return dto;
    }

    @Override
    public List<OrderBriefDTO> listByUser(Long userId, int limit) {
        OrderListByUserQuery query = new OrderListByUserQuery();
        query.setUserId(userId);
        query.setLimit(limit);
        return queryApplicationService.listByUser(query).stream()
                .map(this::toBrief).toList();
    }

    @Override
    public List<OrderBriefDTO> listByCompanion(Long companionId, int limit) {
        OrderListByCompanionQuery query = new OrderListByCompanionQuery();
        query.setCompanionId(companionId);
        query.setLimit(limit);
        return queryApplicationService.listByCompanion(query).stream()
                .map(this::toBrief).toList();
    }

    @Override
    public List<OrderBriefDTO> listByStudio(Long studioId, int limit) {
        OrderListByStudioQuery query = new OrderListByStudioQuery();
        query.setStudioId(studioId);
        query.setLimit(limit);
        return queryApplicationService.listByStudio(query).stream()
                .map(this::toBrief).toList();
    }

    private OrderBriefDTO toBrief(com.novaplay.module.order.application.dto.OrderListItemDTO item) {
        OrderBriefDTO dto = new OrderBriefDTO();
        dto.setOrderId(item.getOrderId());
        dto.setOrderNo(item.getOrderNo());
        dto.setUserId(item.getUserId());
        dto.setCompanionId(item.getCompanionId());
        dto.setStudioId(item.getStudioId());
        dto.setStatus(item.getStatus());
        dto.setPayAmount(item.getPayAmount());
        dto.setGameName(item.getGameName());
        dto.setServiceTitle(item.getServiceTitle());
        dto.setCreatedAt(item.getCreatedAt());
        return dto;
    }
}
