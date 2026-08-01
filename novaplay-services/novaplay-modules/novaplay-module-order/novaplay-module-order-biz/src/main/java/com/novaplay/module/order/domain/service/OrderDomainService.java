package com.novaplay.module.order.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.order.domain.enums.OrderErrorCode;
import com.novaplay.module.order.domain.gateway.CompanionGateway;
import com.novaplay.module.order.domain.gateway.GameGateway;
import com.novaplay.module.order.domain.gateway.StudioGateway;
import com.novaplay.module.order.domain.gateway.UserGateway;
import com.novaplay.module.order.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class OrderDomainService {

    private final OrderRepository orderRepository;
    private final UserGateway userGateway;
    private final CompanionGateway companionGateway;
    private final StudioGateway studioGateway;
    private final GameGateway gameGateway;

    public void assertCanCreate(Long userId, Long companionId, Long studioId, Long gameId, Long serviceId) {
        if (!userGateway.isActive(userId)) {
            throw new BusinessException(OrderErrorCode.USER_NOT_ACTIVE);
        }
        if (!companionGateway.isCertified(companionId)) {
            throw new BusinessException(OrderErrorCode.COMPANION_NOT_CERTIFIED);
        }
        if (!gameGateway.isEnabled(gameId)) {
            throw new BusinessException(OrderErrorCode.GAME_NOT_ENABLED);
        }
        if (studioId != null && !studioGateway.isActive(studioId)) {
            throw new BusinessException(OrderErrorCode.STUDIO_NOT_ACTIVE);
        }
        if (serviceId != null && !companionGateway.hasService(companionId, serviceId)) {
            throw new BusinessException(OrderErrorCode.SERVICE_NOT_FOUND);
        }
        if (orderRepository.existsActiveOrder(userId, companionId)) {
            throw new BusinessException(OrderErrorCode.DUPLICATE_ORDER);
        }
    }

    public void assertUserCanOperate(Long orderUserId, Long operatorUserId) {
        if (!OrderSpecification.isOwnedByUser(orderUserId, operatorUserId)) {
            throw new BusinessException(OrderErrorCode.PERMISSION_DENIED);
        }
    }

    public void assertCompanionCanOperate(Long orderCompanionId, Long operatorCompanionId) {
        if (!OrderSpecification.isOwnedByCompanion(orderCompanionId, operatorCompanionId)) {
            throw new BusinessException(OrderErrorCode.PERMISSION_DENIED);
        }
    }
}
