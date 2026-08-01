package com.novaplay.module.order.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.order.domain.enums.OrderStatus;
import com.novaplay.module.order.domain.model.Order;
import com.novaplay.module.order.domain.model.OrderItem;
import com.novaplay.module.order.domain.model.OrderStatusLog;
import com.novaplay.module.order.domain.repository.OrderRepository;
import com.novaplay.module.order.domain.repository.OrderSearchCriteria;
import com.novaplay.module.order.domain.repository.OrderStatisticsCriteria;
import com.novaplay.module.order.domain.repository.OrderStatisticsSummary;
import com.novaplay.module.order.infrastructure.converter.OrderPersistenceConverter;
import com.novaplay.module.order.infrastructure.persistence.dataobject.OrderItemDO;
import com.novaplay.module.order.infrastructure.persistence.dataobject.OrderOrderDO;
import com.novaplay.module.order.infrastructure.persistence.dataobject.OrderStatusLogDO;
import com.novaplay.module.order.infrastructure.persistence.mapper.OrderItemMapper;
import com.novaplay.module.order.infrastructure.persistence.mapper.OrderOrderMapper;
import com.novaplay.module.order.infrastructure.persistence.mapper.OrderStatusLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class OrderRepositoryImpl implements OrderRepository {

    private final OrderOrderMapper orderMapper;
    private final OrderItemMapper itemMapper;
    private final OrderStatusLogMapper statusLogMapper;

    @Override
    public Optional<Order> findById(Long id) {
        OrderOrderDO row = orderMapper.selectById(id);
        if (row == null) {
            return Optional.empty();
        }
        return Optional.of(loadAggregate(row));
    }

    @Override
    public Optional<Order> findByOrderNo(String orderNo) {
        OrderOrderDO row = orderMapper.selectOne(Wrappers.lambdaQuery(OrderOrderDO.class)
                .eq(OrderOrderDO::getOrderNo, orderNo).last("LIMIT 1"));
        if (row == null) {
            return Optional.empty();
        }
        return Optional.of(loadAggregate(row));
    }

    @Override
    public Order save(Order order) {
        OrderOrderDO d = OrderPersistenceConverter.toOrderDO(order);
        orderMapper.insert(d);
        for (OrderItem item : order.getItems()) {
            OrderItemDO itemDO = OrderPersistenceConverter.toItemDO(item, d.getId());
            itemMapper.insert(itemDO);
        }
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(Order order) {
        OrderOrderDO d = OrderPersistenceConverter.toOrderDO(order);
        d.setId(order.getId());
        orderMapper.updateById(d);
    }

    @Override
    public void saveStatusLogs(List<OrderStatusLog> logs) {
        if (logs == null || logs.isEmpty()) {
            return;
        }
        for (OrderStatusLog log : logs) {
            OrderStatusLogDO d = OrderPersistenceConverter.toStatusLogDO(log);
            if (log.getOrderId() == null && d.getOrderId() == null) {
                continue;
            }
            statusLogMapper.insert(d);
        }
    }

    @Override
    public List<Order> search(OrderSearchCriteria criteria, int offset, int limit) {
        return orderMapper.selectList(buildQuery(criteria)
                        .orderByDesc(OrderOrderDO::getCreateTime)
                        .last("LIMIT " + offset + "," + limit))
                .stream().map(this::loadAggregate).toList();
    }

    @Override
    public long count(OrderSearchCriteria criteria) {
        return orderMapper.selectCount(buildQuery(criteria));
    }

    @Override
    public OrderStatisticsSummary countStatistics(OrderStatisticsCriteria criteria) {
        List<OrderOrderDO> rows = orderMapper.selectList(buildStatisticsQuery(criteria));
        long completed = rows.stream()
                .filter(r -> OrderStatus.COMPLETED.name().equals(r.getStatus())).count();
        long cancelled = rows.stream()
                .filter(r -> OrderStatus.CANCELLED.name().equals(r.getStatus())).count();
        long totalAmount = rows.stream().mapToLong(r -> r.getTotalAmount() == null ? 0L : r.getTotalAmount()).sum();
        long totalPayAmount = rows.stream().mapToLong(r -> r.getPayAmount() == null ? 0L : r.getPayAmount()).sum();
        return OrderStatisticsSummary.builder()
                .totalCount(rows.size())
                .completedCount(completed)
                .cancelledCount(cancelled)
                .totalAmount(totalAmount)
                .totalPayAmount(totalPayAmount)
                .build();
    }

    @Override
    public boolean existsActiveOrder(Long userId, Long companionId) {
        return orderMapper.selectCount(Wrappers.lambdaQuery(OrderOrderDO.class)
                .eq(OrderOrderDO::getUserId, userId)
                .eq(OrderOrderDO::getCompanionId, companionId)
                .in(OrderOrderDO::getStatus, activeStatusNames())) > 0;
    }

    @Override
    public List<Order> findByUserId(Long userId, int limit) {
        return orderMapper.selectList(Wrappers.lambdaQuery(OrderOrderDO.class)
                        .eq(OrderOrderDO::getUserId, userId)
                        .orderByDesc(OrderOrderDO::getCreateTime)
                        .last("LIMIT " + limit))
                .stream().map(this::loadAggregate).toList();
    }

    @Override
    public List<Order> findByCompanionId(Long companionId, int limit) {
        return orderMapper.selectList(Wrappers.lambdaQuery(OrderOrderDO.class)
                        .eq(OrderOrderDO::getCompanionId, companionId)
                        .orderByDesc(OrderOrderDO::getCreateTime)
                        .last("LIMIT " + limit))
                .stream().map(this::loadAggregate).toList();
    }

    @Override
    public List<Order> findByStudioId(Long studioId, int limit) {
        return orderMapper.selectList(Wrappers.lambdaQuery(OrderOrderDO.class)
                        .eq(OrderOrderDO::getStudioId, studioId)
                        .orderByDesc(OrderOrderDO::getCreateTime)
                        .last("LIMIT " + limit))
                .stream().map(this::loadAggregate).toList();
    }

    private Order loadAggregate(OrderOrderDO row) {
        List<OrderItemDO> items = itemMapper.selectList(Wrappers.lambdaQuery(OrderItemDO.class)
                .eq(OrderItemDO::getOrderId, row.getId()));
        List<OrderStatusLogDO> logs = statusLogMapper.selectList(Wrappers.lambdaQuery(OrderStatusLogDO.class)
                .eq(OrderStatusLogDO::getOrderId, row.getId())
                .orderByAsc(OrderStatusLogDO::getCreateTime));
        return OrderPersistenceConverter.toOrderDomain(row, items, logs);
    }

    private com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OrderOrderDO> buildQuery(
            OrderSearchCriteria criteria) {
        var q = Wrappers.lambdaQuery(OrderOrderDO.class);
        if (criteria.getUserId() != null) {
            q.eq(OrderOrderDO::getUserId, criteria.getUserId());
        }
        if (criteria.getCompanionId() != null) {
            q.eq(OrderOrderDO::getCompanionId, criteria.getCompanionId());
        }
        if (criteria.getStudioId() != null) {
            q.eq(OrderOrderDO::getStudioId, criteria.getStudioId());
        }
        if (criteria.getStatus() != null) {
            q.eq(OrderOrderDO::getStatus, criteria.getStatus().name());
        }
        if (criteria.getOrderNo() != null) {
            q.eq(OrderOrderDO::getOrderNo, criteria.getOrderNo());
        }
        if (criteria.getCreatedFrom() != null) {
            q.ge(OrderOrderDO::getCreateTime, criteria.getCreatedFrom());
        }
        if (criteria.getCreatedTo() != null) {
            q.le(OrderOrderDO::getCreateTime, criteria.getCreatedTo());
        }
        return q;
    }

    private com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OrderOrderDO> buildStatisticsQuery(
            OrderStatisticsCriteria criteria) {
        var q = Wrappers.lambdaQuery(OrderOrderDO.class);
        if (criteria.getUserId() != null) {
            q.eq(OrderOrderDO::getUserId, criteria.getUserId());
        }
        if (criteria.getCompanionId() != null) {
            q.eq(OrderOrderDO::getCompanionId, criteria.getCompanionId());
        }
        if (criteria.getStudioId() != null) {
            q.eq(OrderOrderDO::getStudioId, criteria.getStudioId());
        }
        return q;
    }

    private List<String> activeStatusNames() {
        return List.of(
                OrderStatus.PENDING_PAYMENT.name(),
                OrderStatus.PAID.name(),
                OrderStatus.PENDING_ACCEPT.name(),
                OrderStatus.ACCEPTED.name(),
                OrderStatus.IN_SERVICE.name(),
                OrderStatus.PENDING_CONFIRM.name(),
                OrderStatus.PENDING_REVIEW.name()
        );
    }
}
