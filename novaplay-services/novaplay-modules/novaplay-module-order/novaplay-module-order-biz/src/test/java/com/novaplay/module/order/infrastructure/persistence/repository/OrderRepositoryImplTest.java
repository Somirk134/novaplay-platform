package com.novaplay.module.order.infrastructure.persistence.repository;

import com.novaplay.module.order.domain.enums.FulfillType;
import com.novaplay.module.order.domain.enums.OrderStatus;
import com.novaplay.module.order.domain.model.Order;
import com.novaplay.module.order.domain.model.OrderFactory;
import com.novaplay.module.order.domain.model.vo.OrderNo;
import com.novaplay.module.order.domain.model.vo.OrderSnapshot;
import com.novaplay.module.order.infrastructure.persistence.dataobject.OrderOrderDO;
import com.novaplay.module.order.infrastructure.persistence.mapper.OrderItemMapper;
import com.novaplay.module.order.infrastructure.persistence.mapper.OrderOrderMapper;
import com.novaplay.module.order.infrastructure.persistence.mapper.OrderStatusLogMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderRepositoryImplTest {

    @Mock private OrderOrderMapper orderMapper;
    @Mock private OrderItemMapper itemMapper;
    @Mock private OrderStatusLogMapper statusLogMapper;
    @InjectMocks private OrderRepositoryImpl repository;

    private OrderOrderDO fullRow() {
        OrderOrderDO d = new OrderOrderDO();
        d.setId(1L);
        d.setOrderNo("O001");
        d.setUserId(100L);
        d.setCompanionId(200L);
        d.setGameId(1L);
        d.setServiceId(10L);
        d.setFulfillType(FulfillType.DIRECT.name());
        d.setStatus(OrderStatus.PENDING_PAYMENT.name());
        d.setPricingType("PER_GAME");
        d.setQuantity(1);
        d.setUnitPrice(1000L);
        d.setTotalAmount(1000L);
        d.setDiscountAmount(0L);
        d.setPointDeductAmount(0L);
        d.setPayAmount(1000L);
        d.setExtJson("{\"game\":{\"gameId\":1,\"gameName\":\"王者荣耀\"}}");
        return d;
    }

    @Test
    @DisplayName("findById maps domain aggregate")
    void findById() {
        when(orderMapper.selectById(1L)).thenReturn(fullRow());
        when(itemMapper.selectList(any())).thenReturn(List.of());
        when(statusLogMapper.selectList(any())).thenReturn(List.of());
        Optional<Order> found = repository.findById(1L);
        assertThat(found).isPresent();
        assertThat(found.get().getStatus()).isEqualTo(OrderStatus.PENDING_PAYMENT);
        assertThat(found.get().getSnapshot().getGame().getGameName()).isEqualTo("王者荣耀");
    }

    @Test
    @DisplayName("update projects aggregate to DO")
    void update() {
        Order order = OrderFactory.createPending(OrderNo.of("O001"), 100L, 200L, null, 1L, 10L,
                FulfillType.DIRECT, null, "PER_GAME", 1, 1000L, 0L, null, 0L, null,
                OrderSnapshot.builder().build(), LocalDateTime.now());
        Order built = Order.builder().id(1L).orderNo(order.getOrderNo())
                .userId(order.getUserId()).companionId(order.getCompanionId())
                .gameId(order.getGameId()).serviceId(order.getServiceId())
                .fulfillType(order.getFulfillType()).status(order.getStatus())
                .pricingType(order.getPricingType()).quantity(order.getQuantity())
                .unitPrice(order.getUnitPrice()).totalAmount(order.getTotalAmount())
                .discountAmount(order.getDiscountAmount()).pointDeductAmount(order.getPointDeductAmount())
                .payAmount(order.getPayAmount()).platformFeeRate(order.getPlatformFeeRate())
                .platformFee(order.getPlatformFee()).snapshot(order.getSnapshot())
                .items(order.getItems()).statusLogs(order.getStatusLogs())
                .expirePayAt(order.getExpirePayAt()).createdAt(order.getCreatedAt())
                .build();
        repository.update(built);
        ArgumentCaptor<OrderOrderDO> captor = ArgumentCaptor.forClass(OrderOrderDO.class);
        verify(orderMapper).updateById(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(OrderStatus.PENDING_PAYMENT.name());
    }
}
