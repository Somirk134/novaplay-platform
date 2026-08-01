package com.novaplay.module.order.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.id.IdService;
import com.novaplay.module.companion.api.dto.ServicePriceDTO;
import com.novaplay.module.order.application.command.CreateOrderCommand;
import com.novaplay.module.order.domain.enums.FulfillType;
import com.novaplay.module.order.domain.enums.OrderStatus;
import com.novaplay.module.order.domain.gateway.*;
import com.novaplay.module.order.domain.model.Order;
import com.novaplay.module.order.domain.model.vo.OrderNo;
import com.novaplay.module.order.domain.repository.OrderRepository;
import com.novaplay.module.order.domain.service.OrderDomainService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderApplicationServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private OrderDomainService orderDomainService;
    @Mock private UserGateway userGateway;
    @Mock private CompanionGateway companionGateway;
    @Mock private StudioGateway studioGateway;
    @Mock private GameGateway gameGateway;
    @Mock private PaymentGateway paymentGateway;
    @Mock private WalletGateway walletGateway;
    @Mock private ReviewGateway reviewGateway;
    @Mock private StatisticsGateway statisticsGateway;
    @Mock private OrderCacheGateway cacheGateway;
    @Mock private DomainEventPublisher eventPublisher;
    @Mock private IdService idService;
    private final Clock clock = Clock.fixed(Instant.parse("2026-08-01T00:00:00Z"), ZoneId.of("UTC"));

    private OrderApplicationService service() {
        return new OrderApplicationService(
                orderRepository, orderDomainService, userGateway, companionGateway,
                studioGateway, gameGateway, paymentGateway, walletGateway, reviewGateway,
                statisticsGateway, cacheGateway, eventPublisher, idService, clock);
    }

    @Test
    @DisplayName("create submits new order")
    void create() {
        when(idService.nextIdStr()).thenReturn("12345");
        ServicePriceDTO price = new ServicePriceDTO();
        price.setPricingType("PER_GAME");
        price.setUnitPrice(1000L);
        when(companionGateway.findPrice(10L, "PER_GAME")).thenReturn(Optional.of(price));
        when(userGateway.getUserNo(1L)).thenReturn("U001");
        when(userGateway.getNickname(1L)).thenReturn("用户");
        when(companionGateway.getUserId(2L)).thenReturn(20L);
        when(companionGateway.getCompanionNo(2L)).thenReturn("C001");
        when(companionGateway.getNickname(2L)).thenReturn("陪玩");
        when(gameGateway.getGameName(1L)).thenReturn("王者荣耀");
        when(companionGateway.getServiceTitle(10L)).thenReturn("上分服务");
        when(orderRepository.save(any())).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            return Order.builder()
                    .id(100L)
                    .orderNo(o.getOrderNo())
                    .userId(o.getUserId())
                    .companionId(o.getCompanionId())
                    .status(OrderStatus.PENDING_PAYMENT)
                    .payAmount(o.getPayAmount())
                    .build();
        });

        CreateOrderCommand cmd = new CreateOrderCommand();
        cmd.setUserId(1L);
        cmd.setCompanionId(2L);
        cmd.setGameId(1L);
        cmd.setServiceId(10L);
        cmd.setFulfillType(FulfillType.DIRECT);
        cmd.setPricingType("PER_GAME");
        cmd.setQuantity(1);

        Long orderId = service().create(cmd);

        assertThat(orderId).isEqualTo(100L);
        verify(orderDomainService).assertCanCreate(1L, 2L, null, 1L, 10L);
        verify(paymentGateway).createPayment(100L, "O12345", 1L, 1000L);
    }
}
