package com.novaplay.module.order.config;

import com.novaplay.module.order.domain.model.Order;
import com.novaplay.module.order.domain.model.OrderStatusLog;
import com.novaplay.module.order.domain.repository.OrderRepository;
import com.novaplay.module.order.domain.repository.OrderSearchCriteria;
import com.novaplay.module.order.domain.repository.OrderStatisticsCriteria;
import com.novaplay.module.order.domain.repository.OrderStatisticsSummary;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.List;
import java.util.Optional;

@Configuration
@Profile("standalone")
public class StandaloneOrderPersistenceConfiguration {

    @Bean
    public OrderRepository orderRepository() {
        return new OrderRepository() {
            @Override public Optional<Order> findById(Long id) { return Optional.empty(); }
            @Override public Optional<Order> findByOrderNo(String orderNo) { return Optional.empty(); }
            @Override public Order save(Order order) { return order; }
            @Override public void update(Order order) { }
            @Override public void saveStatusLogs(List<OrderStatusLog> logs) { }
            @Override public List<Order> search(OrderSearchCriteria criteria, int offset, int limit) { return List.of(); }
            @Override public long count(OrderSearchCriteria criteria) { return 0L; }
            @Override public OrderStatisticsSummary countStatistics(OrderStatisticsCriteria criteria) {
                return OrderStatisticsSummary.builder().build();
            }
            @Override public boolean existsActiveOrder(Long userId, Long companionId) { return false; }
            @Override public List<Order> findByUserId(Long userId, int limit) { return List.of(); }
            @Override public List<Order> findByCompanionId(Long companionId, int limit) { return List.of(); }
            @Override public List<Order> findByStudioId(Long studioId, int limit) { return List.of(); }
        };
    }
}
