package com.novaplay.module.user.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.user.domain.enums.DeactivateStatus;
import com.novaplay.module.user.domain.model.DeactivateApply;
import com.novaplay.module.user.domain.repository.DeactivateApplyRepository;
import com.novaplay.module.user.infrastructure.persistence.dataobject.UserDeactivateApplyDO;
import com.novaplay.module.user.infrastructure.persistence.mapper.UserDeactivateApplyMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Deactivation apply repository backed by user_deactivate_apply.
 */
@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class DeactivateApplyRepositoryImpl implements DeactivateApplyRepository {

    private final UserDeactivateApplyMapper applyMapper;

    @Override
    public Optional<DeactivateApply> findById(Long id) {
        return Optional.ofNullable(applyMapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public Optional<DeactivateApply> findOngoingByUserId(Long userId) {
        UserDeactivateApplyDO found = applyMapper.selectOne(
                Wrappers.lambdaQuery(UserDeactivateApplyDO.class)
                        .eq(UserDeactivateApplyDO::getUserId, userId)
                        .in(UserDeactivateApplyDO::getStatus, List.of(
                                DeactivateStatus.PENDING.name(), DeactivateStatus.COOLING.name()))
                        .orderByDesc(UserDeactivateApplyDO::getId)
                        .last("LIMIT 1"));
        return Optional.ofNullable(found).map(this::toDomain);
    }

    @Override
    public DeactivateApply save(DeactivateApply apply) {
        UserDeactivateApplyDO applyDO = toDataObject(apply);
        applyMapper.insert(applyDO);
        return toDomain(applyMapper.selectById(applyDO.getId()));
    }

    @Override
    public void update(DeactivateApply apply) {
        UserDeactivateApplyDO applyDO = toDataObject(apply);
        applyDO.setId(apply.getId());
        applyMapper.updateById(applyDO);
    }

    private DeactivateApply toDomain(UserDeactivateApplyDO d) {
        return DeactivateApply.builder()
                .id(d.getId())
                .userId(d.getUserId())
                .status(DeactivateStatus.valueOf(d.getStatus()))
                .reason(d.getReason())
                .coolingEndAt(d.getCoolingEndAt())
                .completedAt(d.getCompletedAt())
                .build();
    }

    private UserDeactivateApplyDO toDataObject(DeactivateApply apply) {
        UserDeactivateApplyDO d = new UserDeactivateApplyDO();
        d.setUserId(apply.getUserId());
        d.setStatus(apply.getStatus().name());
        d.setReason(apply.getReason());
        d.setCoolingEndAt(apply.getCoolingEndAt());
        d.setCompletedAt(apply.getCompletedAt());
        return d;
    }
}
