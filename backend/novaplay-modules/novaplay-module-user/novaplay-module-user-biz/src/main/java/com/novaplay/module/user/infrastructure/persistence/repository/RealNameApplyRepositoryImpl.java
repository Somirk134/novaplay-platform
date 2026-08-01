package com.novaplay.module.user.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.user.domain.enums.RealNameStatus;
import com.novaplay.module.user.domain.model.RealNameApply;
import com.novaplay.module.user.domain.model.vo.IdCardNo;
import com.novaplay.module.user.domain.model.vo.RealName;
import com.novaplay.module.user.domain.repository.RealNameApplyRepository;
import com.novaplay.module.user.infrastructure.persistence.UserSensitiveFieldCodec;
import com.novaplay.module.user.infrastructure.persistence.dataobject.UserRealNameApplyDO;
import com.novaplay.module.user.infrastructure.persistence.mapper.UserRealNameApplyMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Real-name apply repository backed by user_real_name_apply. Owns the
 * enc/hash handling of the real name and ID card columns.
 */
@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class RealNameApplyRepositoryImpl implements RealNameApplyRepository {

    private final UserRealNameApplyMapper applyMapper;
    private final UserSensitiveFieldCodec codec;

    @Override
    public Optional<RealNameApply> findById(Long id) {
        return Optional.ofNullable(applyMapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public Optional<RealNameApply> findLatestByUserId(Long userId) {
        UserRealNameApplyDO found = applyMapper.selectOne(
                Wrappers.lambdaQuery(UserRealNameApplyDO.class)
                        .eq(UserRealNameApplyDO::getUserId, userId)
                        .orderByDesc(UserRealNameApplyDO::getId)
                        .last("LIMIT 1"));
        return Optional.ofNullable(found).map(this::toDomain);
    }

    @Override
    public boolean existsApprovedByIdCard(IdCardNo idCard) {
        return applyMapper.exists(Wrappers.lambdaQuery(UserRealNameApplyDO.class)
                .eq(UserRealNameApplyDO::getIdCardHash, codec.hash(idCard.value()))
                .eq(UserRealNameApplyDO::getStatus, RealNameStatus.APPROVED.name()));
    }

    @Override
    public RealNameApply save(RealNameApply apply) {
        UserRealNameApplyDO applyDO = toDataObject(apply);
        applyMapper.insert(applyDO);
        return toDomain(applyMapper.selectById(applyDO.getId()));
    }

    @Override
    public void update(RealNameApply apply) {
        UserRealNameApplyDO applyDO = toDataObject(apply);
        applyDO.setId(apply.getId());
        applyMapper.updateById(applyDO);
    }

    private RealNameApply toDomain(UserRealNameApplyDO d) {
        return RealNameApply.builder()
                .id(d.getId())
                .userId(d.getUserId())
                .realName(RealName.of(codec.decrypt(d.getRealNameEnc())))
                .idCard(IdCardNo.of(codec.decrypt(d.getIdCardEnc())))
                .faceVerifyId(d.getFaceVerifyId())
                .faceVerifyResult(d.getFaceVerifyResult())
                .status(RealNameStatus.valueOf(d.getStatus()))
                .auditTaskId(d.getAuditTaskId())
                .rejectReason(d.getRejectReason())
                .approvedAt(d.getApprovedAt())
                .build();
    }

    private UserRealNameApplyDO toDataObject(RealNameApply apply) {
        UserRealNameApplyDO d = new UserRealNameApplyDO();
        d.setUserId(apply.getUserId());
        d.setRealNameEnc(codec.encrypt(apply.getRealName().value()));
        d.setIdCardEnc(codec.encrypt(apply.getIdCard().value()));
        d.setIdCardHash(codec.hash(apply.getIdCard().value()));
        d.setFaceVerifyId(apply.getFaceVerifyId());
        d.setFaceVerifyResult(apply.getFaceVerifyResult());
        d.setStatus(apply.getStatus().name());
        d.setAuditTaskId(apply.getAuditTaskId());
        d.setRejectReason(apply.getRejectReason());
        d.setApprovedAt(apply.getApprovedAt());
        return d;
    }
}
