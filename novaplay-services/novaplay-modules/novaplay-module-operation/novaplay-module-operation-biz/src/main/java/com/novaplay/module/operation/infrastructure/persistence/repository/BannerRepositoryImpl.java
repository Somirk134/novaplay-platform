package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.operation.domain.enums.BannerStatus;
import com.novaplay.module.operation.domain.model.Banner;
import com.novaplay.module.operation.domain.repository.BannerRepository;
import com.novaplay.module.operation.infrastructure.converter.OperationPersistenceConverter;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.BannerDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.BannerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class BannerRepositoryImpl implements BannerRepository {
    private final BannerMapper mapper;

    @Override public Optional<Banner> findById(Long id) {
        BannerDO row = mapper.selectById(id);
        return Optional.ofNullable(OperationPersistenceConverter.toBanner(row));
    }

    @Override public List<Banner> findBySlot(String slotCode) {
        return mapper.selectList(Wrappers.lambdaQuery(BannerDO.class)
                .eq(BannerDO::getSlotCode, slotCode)
                .eq(BannerDO::getDeleted, 0)
                .orderByAsc(BannerDO::getSortOrder, BannerDO::getId))
                .stream().map(OperationPersistenceConverter::toBanner).toList();
    }

    @Override public List<Banner> findActiveBySlot(String slotCode) {
        LocalDateTime now = LocalDateTime.now();
        return mapper.selectList(Wrappers.lambdaQuery(BannerDO.class)
                .eq(BannerDO::getSlotCode, slotCode)
                .eq(BannerDO::getStatus, BannerStatus.ONLINE.name())
                .eq(BannerDO::getDeleted, 0)
                .le(BannerDO::getStartAt, now).ge(BannerDO::getEndAt, now)
                .orderByAsc(BannerDO::getSortOrder, BannerDO::getId))
                .stream().map(OperationPersistenceConverter::toBanner).toList();
    }

    @Override public Banner save(Banner banner) {
        BannerDO row = OperationPersistenceConverter.toBannerDO(banner);
        mapper.insert(row);
        return Banner.builder()
                .id(row.getId()).slotCode(banner.getSlotCode()).title(banner.getTitle())
                .imageUrl(banner.getImageUrl()).linkTarget(banner.getLinkTarget())
                .sortOrder(banner.getSortOrder()).timeWindow(banner.getTimeWindow())
                .status(banner.getStatus()).extJson(banner.getExtJson()).deleted(banner.isDeleted())
                .build();
    }

    @Override public void update(Banner banner) { mapper.updateById(OperationPersistenceConverter.toBannerDO(banner)); }
    @Override public void deleteById(Long id) { mapper.deleteById(id); }
}
