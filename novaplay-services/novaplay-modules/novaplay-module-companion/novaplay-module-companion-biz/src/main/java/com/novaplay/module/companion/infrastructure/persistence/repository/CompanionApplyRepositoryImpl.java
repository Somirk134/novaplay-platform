package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.companion.domain.enums.ApplyStatus;
import com.novaplay.module.companion.domain.model.CompanionApply;
import com.novaplay.module.companion.domain.model.VerifyMaterial;
import com.novaplay.module.companion.domain.repository.CompanionApplyRepository;
import com.novaplay.module.companion.infrastructure.converter.CompanionPersistenceConverter;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionApplyDO;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionVerifyMaterialDO;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionApplyMapper;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionVerifyMaterialMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class CompanionApplyRepositoryImpl implements CompanionApplyRepository {

    private final CompanionApplyMapper applyMapper;
    private final CompanionVerifyMaterialMapper materialMapper;

    @Override
    public Optional<CompanionApply> findById(Long id) {
        CompanionApplyDO d = applyMapper.selectById(id);
        if (d == null) return Optional.empty();
        return Optional.of(loadWithMaterials(d));
    }

    @Override
    public Optional<CompanionApply> findPendingByUserId(Long userId) {
        CompanionApplyDO d = applyMapper.selectOne(Wrappers.lambdaQuery(CompanionApplyDO.class)
                .eq(CompanionApplyDO::getUserId, userId)
                .eq(CompanionApplyDO::getStatus, ApplyStatus.PENDING.name())
                .last("LIMIT 1"));
        return Optional.ofNullable(d).map(this::loadWithMaterials);
    }

    @Override
    public List<CompanionApply> search(ApplyStatus status, Long userId, String applyNo, int offset, int limit) {
        var wrapper = Wrappers.lambdaQuery(CompanionApplyDO.class)
                .eq(status != null, CompanionApplyDO::getStatus, status == null ? null : status.name())
                .eq(userId != null, CompanionApplyDO::getUserId, userId)
                .like(applyNo != null && !applyNo.isBlank(), CompanionApplyDO::getApplyNo, applyNo)
                .orderByDesc(CompanionApplyDO::getId)
                .last("LIMIT " + offset + "," + limit);
        return applyMapper.selectList(wrapper).stream().map(this::loadWithMaterials).toList();
    }

    @Override
    public long count(ApplyStatus status, Long userId, String applyNo) {
        var wrapper = Wrappers.lambdaQuery(CompanionApplyDO.class)
                .eq(status != null, CompanionApplyDO::getStatus, status == null ? null : status.name())
                .eq(userId != null, CompanionApplyDO::getUserId, userId)
                .like(applyNo != null && !applyNo.isBlank(), CompanionApplyDO::getApplyNo, applyNo);
        return applyMapper.selectCount(wrapper);
    }

    private CompanionApply loadWithMaterials(CompanionApplyDO d) {
        List<VerifyMaterial> materials = materialMapper.selectList(
                Wrappers.lambdaQuery(CompanionVerifyMaterialDO.class)
                        .eq(CompanionVerifyMaterialDO::getBizId, d.getId()))
                .stream().map(CompanionPersistenceConverter::toMaterialDomain).toList();
        return CompanionPersistenceConverter.toApplyDomain(d, materials);
    }

    @Override
    public CompanionApply save(CompanionApply apply) {
        CompanionApplyDO d = CompanionPersistenceConverter.toApplyDO(apply);
        applyMapper.insert(d);
        for (VerifyMaterial m : apply.materials()) {
            CompanionVerifyMaterialDO md = CompanionPersistenceConverter.toMaterialDO(m);
            md.setBizId(d.getId());
            materialMapper.insert(md);
        }
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(CompanionApply apply) {
        CompanionApplyDO d = CompanionPersistenceConverter.toApplyDO(apply);
        d.setId(apply.getId());
        applyMapper.updateById(d);
    }
}
