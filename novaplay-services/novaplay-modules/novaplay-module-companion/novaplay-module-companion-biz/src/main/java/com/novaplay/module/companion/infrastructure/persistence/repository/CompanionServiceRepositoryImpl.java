package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.companion.domain.model.CompanionService;
import com.novaplay.module.companion.domain.model.ServicePrice;
import com.novaplay.module.companion.domain.repository.CompanionServiceRepository;
import com.novaplay.module.companion.infrastructure.converter.CompanionPersistenceConverter;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionPriceDO;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionServiceDO;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionPriceMapper;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionServiceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class CompanionServiceRepositoryImpl implements CompanionServiceRepository {

    private final CompanionServiceMapper serviceMapper;
    private final CompanionPriceMapper priceMapper;

    @Override
    public Optional<CompanionService> findById(Long id) {
        CompanionServiceDO d = serviceMapper.selectById(id);
        return Optional.ofNullable(d).map(this::loadWithPrices);
    }

    @Override
    public List<CompanionService> findByCompanionId(Long companionId) {
        return serviceMapper.selectList(Wrappers.lambdaQuery(CompanionServiceDO.class)
                        .eq(CompanionServiceDO::getCompanionId, companionId))
                .stream().map(this::loadWithPrices).toList();
    }

    @Override
    public CompanionService save(CompanionService service) {
        CompanionServiceDO d = CompanionPersistenceConverter.toServiceDO(service);
        serviceMapper.insert(d);
        savePrices(d.getId(), service);
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(CompanionService service) {
        CompanionServiceDO d = CompanionPersistenceConverter.toServiceDO(service);
        d.setId(service.getId());
        serviceMapper.updateById(d);
        priceMapper.delete(Wrappers.lambdaQuery(CompanionPriceDO.class)
                .eq(CompanionPriceDO::getServiceId, service.getId()));
        savePrices(service.getId(), service);
    }

    private CompanionService loadWithPrices(CompanionServiceDO d) {
        List<ServicePrice> prices = priceMapper.selectList(Wrappers.lambdaQuery(CompanionPriceDO.class)
                        .eq(CompanionPriceDO::getServiceId, d.getId()))
                .stream().map(CompanionPersistenceConverter::toPriceDomain).toList();
        return CompanionPersistenceConverter.toServiceDomain(d, prices);
    }

    private void savePrices(Long serviceId, CompanionService service) {
        for (ServicePrice price : service.prices()) {
            CompanionPriceDO pd = CompanionPersistenceConverter.toPriceDO(price);
            pd.setServiceId(serviceId);
            priceMapper.insert(pd);
        }
    }
}
