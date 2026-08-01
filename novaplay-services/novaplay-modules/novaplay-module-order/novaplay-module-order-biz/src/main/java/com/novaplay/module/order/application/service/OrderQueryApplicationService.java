package com.novaplay.module.order.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.order.api.dto.OrderStatisticsDTO;
import com.novaplay.module.order.application.assembler.OrderAssembler;
import com.novaplay.module.order.application.dto.OrderDetailDTO;
import com.novaplay.module.order.application.dto.OrderListItemDTO;
import com.novaplay.module.order.application.dto.OrderSearchResultDTO;
import com.novaplay.module.order.application.query.*;
import com.novaplay.module.order.application.support.OrderCacheKeys;
import com.novaplay.module.order.domain.enums.OrderErrorCode;
import com.novaplay.module.order.domain.model.Order;
import com.novaplay.module.order.domain.repository.OrderRepository;
import com.novaplay.module.order.domain.repository.OrderSearchCriteria;
import com.novaplay.module.order.domain.repository.OrderStatisticsCriteria;
import com.novaplay.module.order.domain.repository.OrderStatisticsSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderQueryApplicationService {

    private final OrderRepository orderRepository;
    private final CacheService cacheService;

    public OrderDetailDTO getDetail(OrderDetailQuery query) {
        String cacheKey = OrderCacheKeys.detail(query.getOrderId());
        Optional<OrderDetailDTO> cached = cacheService.get(cacheKey, OrderDetailDTO.class);
        if (cached.isPresent()) {
            return cached.get();
        }
        Order order = orderRepository.findById(query.getOrderId())
                .orElseThrow(() -> new BusinessException(OrderErrorCode.ORDER_NOT_FOUND));
        OrderDetailDTO dto = OrderAssembler.toDetailDTO(order);
        cacheService.set(cacheKey, dto, OrderCacheKeys.DETAIL_TTL);
        return dto;
    }

    public List<OrderListItemDTO> listByUser(OrderListByUserQuery query) {
        String cacheKey = OrderCacheKeys.user(query.getUserId());
        Optional<List> cached = cacheService.get(cacheKey, List.class);
        if (cached.isPresent()) {
            return (List<OrderListItemDTO>) cached.get();
        }
        List<OrderListItemDTO> items = orderRepository.findByUserId(query.getUserId(), query.getLimit())
                .stream().map(OrderAssembler::toListItemDTO).toList();
        cacheService.set(cacheKey, items, OrderCacheKeys.USER_TTL);
        return items;
    }

    public List<OrderListItemDTO> listByCompanion(OrderListByCompanionQuery query) {
        String cacheKey = OrderCacheKeys.companion(query.getCompanionId());
        Optional<List> cached = cacheService.get(cacheKey, List.class);
        if (cached.isPresent()) {
            return (List<OrderListItemDTO>) cached.get();
        }
        List<OrderListItemDTO> items = orderRepository.findByCompanionId(query.getCompanionId(), query.getLimit())
                .stream().map(OrderAssembler::toListItemDTO).toList();
        cacheService.set(cacheKey, items, OrderCacheKeys.COMPANION_TTL);
        return items;
    }

    public List<OrderListItemDTO> listByStudio(OrderListByStudioQuery query) {
        String cacheKey = OrderCacheKeys.studio(query.getStudioId());
        Optional<List> cached = cacheService.get(cacheKey, List.class);
        if (cached.isPresent()) {
            return (List<OrderListItemDTO>) cached.get();
        }
        List<OrderListItemDTO> items = orderRepository.findByStudioId(query.getStudioId(), query.getLimit())
                .stream().map(OrderAssembler::toListItemDTO).toList();
        cacheService.set(cacheKey, items, OrderCacheKeys.STUDIO_TTL);
        return items;
    }

    public OrderSearchResultDTO search(OrderSearchQuery query) {
        int page = Math.max(0, query.getPage());
        int size = query.getSize() <= 0 ? 20 : query.getSize();
        OrderSearchCriteria criteria = OrderSearchCriteria.builder()
                .userId(query.getUserId())
                .companionId(query.getCompanionId())
                .studioId(query.getStudioId())
                .status(query.getStatus())
                .orderNo(query.getOrderNo())
                .createdFrom(query.getCreatedFrom())
                .createdTo(query.getCreatedTo())
                .build();
        long total = orderRepository.count(criteria);
        List<OrderListItemDTO> items = orderRepository.search(criteria, page * size, size)
                .stream().map(OrderAssembler::toListItemDTO).toList();
        return OrderSearchResultDTO.builder().total(total).items(items).build();
    }

    public OrderStatisticsDTO getUserStatistics(Long userId) {
        return getStatistics(OrderStatisticsCriteria.builder().userId(userId).build());
    }

    public OrderStatisticsDTO getCompanionStatistics(Long companionId) {
        return getStatistics(OrderStatisticsCriteria.builder().companionId(companionId).build());
    }

    public OrderStatisticsDTO getStudioStatistics(Long studioId) {
        return getStatistics(OrderStatisticsCriteria.builder().studioId(studioId).build());
    }

    private OrderStatisticsDTO getStatistics(OrderStatisticsCriteria criteria) {
        String cacheKey = OrderCacheKeys.statistics(criteria.getUserId(),
                criteria.getCompanionId(), criteria.getStudioId());
        Optional<OrderStatisticsDTO> cached = cacheService.get(cacheKey, OrderStatisticsDTO.class);
        if (cached.isPresent()) {
            return cached.get();
        }
        OrderStatisticsSummary summary = orderRepository.countStatistics(criteria);
        OrderStatisticsDTO dto = OrderAssembler.toStatisticsDTO(summary);
        cacheService.set(cacheKey, dto, OrderCacheKeys.STATISTICS_TTL);
        return dto;
    }
}
