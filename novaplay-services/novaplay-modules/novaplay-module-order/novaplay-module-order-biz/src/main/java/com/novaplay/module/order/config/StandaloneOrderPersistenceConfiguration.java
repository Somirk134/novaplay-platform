package com.novaplay.module.order.config;

import com.novaplay.module.order.domain.model.Order;
import com.novaplay.module.order.domain.model.OrderItem;
import com.novaplay.module.order.domain.model.OrderStatusLog;
import com.novaplay.module.order.domain.model.vo.OrderNo;
import com.novaplay.module.order.domain.model.vo.OrderSnapshot;
import com.novaplay.module.order.domain.enums.FulfillType;
import com.novaplay.module.order.domain.enums.OrderStatus;
import com.novaplay.module.order.domain.repository.OrderRepository;
import com.novaplay.module.order.domain.repository.OrderSearchCriteria;
import com.novaplay.module.order.domain.repository.OrderStatisticsCriteria;
import com.novaplay.module.order.domain.repository.OrderStatisticsSummary;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.Comparator;
import java.util.concurrent.ConcurrentHashMap;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Configuration
@Profile("standalone")
public class StandaloneOrderPersistenceConfiguration {

    @Bean
    public OrderRepository orderRepository() {
        Map<Long, Order> orders = new ConcurrentHashMap<>();
        List.of(
                sampleOrder(1528934L, "NP202505280001", 120023L, 340056L, 88012L,
                        OrderStatus.IN_SERVICE, 3000L, LocalDateTime.of(2025, 5, 28, 14, 12, 21)),
                sampleOrder(1528933L, "NP202505280002", 120045L, 340078L, 88012L,
                        OrderStatus.PENDING_ACCEPT, 4500L, LocalDateTime.of(2025, 5, 28, 13, 50, 5)),
                sampleOrder(1528932L, "NP202505280003", 120067L, 340101L, 88005L,
                        OrderStatus.COMPLETED, 6800L, LocalDateTime.of(2025, 5, 27, 18, 30, 12))
        ).forEach(order -> orders.put(order.getId(), order));
        return new OrderRepository() {
            @Override public Optional<Order> findById(Long id) { return Optional.ofNullable(orders.get(id)); }
            @Override public Optional<Order> findByOrderNo(String orderNo) {
                return orders.values().stream().filter(order -> order.getOrderNo().value().equals(orderNo)).findFirst();
            }
            @Override public Order save(Order order) { orders.put(order.getId(), order); return order; }
            @Override public void update(Order order) { orders.put(order.getId(), order); }
            @Override public void saveStatusLogs(List<OrderStatusLog> logs) { }
            @Override public List<Order> search(OrderSearchCriteria criteria, int offset, int limit) {
                return filtered(criteria).stream().skip(offset).limit(limit).toList();
            }
            @Override public long count(OrderSearchCriteria criteria) { return filtered(criteria).size(); }
            @Override public OrderStatisticsSummary countStatistics(OrderStatisticsCriteria criteria) {
                return OrderStatisticsSummary.builder().build();
            }
            @Override public boolean existsActiveOrder(Long userId, Long companionId) { return false; }
            @Override public List<Order> findByUserId(Long userId, int limit) {
                return orders.values().stream().filter(order -> userId.equals(order.getUserId())).limit(limit).toList();
            }
            @Override public List<Order> findByCompanionId(Long companionId, int limit) {
                return orders.values().stream().filter(order -> companionId.equals(order.getCompanionId())).limit(limit).toList();
            }
            @Override public List<Order> findByStudioId(Long studioId, int limit) {
                return orders.values().stream().filter(order -> studioId.equals(order.getStudioId())).limit(limit).toList();
            }

            private List<Order> filtered(OrderSearchCriteria criteria) {
                return orders.values().stream()
                        .filter(order -> criteria.getUserId() == null || criteria.getUserId().equals(order.getUserId()))
                        .filter(order -> criteria.getCompanionId() == null || criteria.getCompanionId().equals(order.getCompanionId()))
                        .filter(order -> criteria.getStudioId() == null || criteria.getStudioId().equals(order.getStudioId()))
                        .filter(order -> criteria.getStatus() == null || criteria.getStatus() == order.getStatus())
                        .filter(order -> criteria.getOrderNo() == null || order.getOrderNo().value().contains(criteria.getOrderNo()))
                        .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                        .toList();
            }
        };
    }

    private static Order sampleOrder(Long id, String orderNo, Long userId, Long companionId, Long studioId,
                                     OrderStatus status, Long payAmount, LocalDateTime createdAt) {
        OrderSnapshot snapshot = OrderSnapshot.builder()
                .game(OrderSnapshot.GamePart.builder().gameId(101L).gameCode("game_1001").gameName("王者荣耀").build())
                .service(OrderSnapshot.ServicePart.builder().serviceId(2001L).serviceNo("SVC20250528001").serviceTitle("荣耀王者上分").build())
                .price(OrderSnapshot.PricePart.builder().pricingType("按时计费").quantity(1).unitPrice(payAmount)
                        .totalAmount(payAmount).discountAmount(0L).payAmount(payAmount).platformFeeRate(new BigDecimal("0.08"))
                        .platformFee(payAmount * 8 / 100).build())
                .build();
        return Order.builder()
                .id(id).orderNo(OrderNo.of(orderNo)).userId(userId).companionId(companionId).studioId(studioId)
                .gameId(101L).serviceId(2001L).fulfillType(FulfillType.DIRECT).status(status).pricingType("HOUR")
                .quantity(1).unitPrice(payAmount).totalAmount(payAmount).discountAmount(0L).payAmount(payAmount)
                .platformFeeRate(new BigDecimal("0.08")).platformFee(payAmount * 8 / 100).userRemark("standalone 联调订单")
                .paidAt(status == OrderStatus.PENDING_ACCEPT ? createdAt.plusMinutes(3) : createdAt.plusMinutes(2))
                .acceptedAt(status == OrderStatus.IN_SERVICE || status == OrderStatus.COMPLETED ? createdAt.plusMinutes(10) : null)
                .serviceStartAt(status == OrderStatus.IN_SERVICE || status == OrderStatus.COMPLETED ? createdAt.plusMinutes(15) : null)
                .serviceEndAt(status == OrderStatus.COMPLETED ? createdAt.plusHours(2) : null)
                .completedAt(status == OrderStatus.COMPLETED ? createdAt.plusHours(2).plusMinutes(5) : null)
                .snapshot(snapshot)
                .items(List.of(OrderItem.create(2001L, "荣耀王者上分", 101L, "王者荣耀", "HOUR", 1, payAmount)))
                .createdAt(createdAt)
                .build();
    }
}
