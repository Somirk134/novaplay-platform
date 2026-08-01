package com.novaplay.module.order.domain.repository;

import com.novaplay.module.order.domain.model.Order;
import com.novaplay.module.order.domain.model.OrderStatusLog;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {

    Optional<Order> findById(Long id);

    Optional<Order> findByOrderNo(String orderNo);

    Order save(Order order);

    void update(Order order);

    void saveStatusLogs(List<OrderStatusLog> logs);

    List<Order> search(OrderSearchCriteria criteria, int offset, int limit);

    long count(OrderSearchCriteria criteria);

    OrderStatisticsSummary countStatistics(OrderStatisticsCriteria criteria);

    boolean existsActiveOrder(Long userId, Long companionId);

    List<Order> findByUserId(Long userId, int limit);

    List<Order> findByCompanionId(Long companionId, int limit);

    List<Order> findByStudioId(Long studioId, int limit);
}
