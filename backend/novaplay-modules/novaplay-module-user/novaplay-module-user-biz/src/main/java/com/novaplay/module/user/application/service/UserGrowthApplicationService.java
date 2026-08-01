package com.novaplay.module.user.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.user.application.assembler.UserAssembler;
import com.novaplay.module.user.application.command.GainGrowthCommand;
import com.novaplay.module.user.application.dto.GrowthInfoDTO;
import com.novaplay.module.user.application.support.UserFinder;
import com.novaplay.module.user.domain.event.LevelUpgradedEvent;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.repository.UserRepository;
import com.novaplay.module.user.domain.service.GrowthPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Growth / level use cases (成长体系): progression query and growth
 * grants; a level-up raises {@code LevelUpgradedEvent}.
 */
@Service
@RequiredArgsConstructor
public class UserGrowthApplicationService {

    private final UserRepository userRepository;
    private final UserFinder userFinder;
    private final UserAssembler userAssembler;
    private final GrowthPolicy growthPolicy;
    private final DomainEventPublisher eventPublisher;

    /**
     * 成长信息.
     */
    public GrowthInfoDTO getGrowthInfo(Long userId) {
        return userAssembler.toGrowthInfoDTO(userFinder.loadUser(userId), growthPolicy);
    }

    /**
     * 经验值/成长值发放，升级时发布事件.
     */
    @Transactional(rollbackFor = Exception.class)
    public void gainGrowth(GainGrowthCommand command) {
        User user = userFinder.loadUser(command.userId());
        int oldLevel = user.getUserLevel();
        int newLevel = user.gainGrowth(command.points(), growthPolicy);
        userRepository.update(user);
        if (newLevel > 0) {
            eventPublisher.publish(new LevelUpgradedEvent(
                    user.getId(), oldLevel, newLevel, user.getGrowthValue()));
        }
    }
}
