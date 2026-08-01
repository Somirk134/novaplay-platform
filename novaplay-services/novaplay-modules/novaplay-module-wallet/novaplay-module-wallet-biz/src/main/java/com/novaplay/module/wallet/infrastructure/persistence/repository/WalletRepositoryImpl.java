package com.novaplay.module.wallet.infrastructure.persistence.repository;

import com.novaplay.module.wallet.domain.model.Wallet;
import com.novaplay.module.wallet.domain.repository.WalletRepository;
import com.novaplay.module.wallet.infrastructure.converter.WalletPersistenceConverter;
import com.novaplay.module.wallet.infrastructure.persistence.dataobject.WalletAccountDO;
import com.novaplay.module.wallet.infrastructure.persistence.mapper.WalletAccountMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import com.novaplay.module.wallet.domain.enums.OwnerType;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class WalletRepositoryImpl implements WalletRepository {
    private final WalletAccountMapper mapper;

    @Override
    public Optional<Wallet> findById(Long id) {
        WalletAccountDO row = mapper.selectById(id);
        return row == null ? Optional.empty() : Optional.of(WalletPersistenceConverter.toWalletDomain(row));
    }

    @Override
    public Optional<Wallet> findByOwner(Long ownerId, OwnerType ownerType) {
        WalletAccountDO row = mapper.selectOne(Wrappers.lambdaQuery(WalletAccountDO.class)
                .eq(WalletAccountDO::getOwnerId, ownerId)
                .eq(WalletAccountDO::getOwnerType, ownerType.name())
                .last("LIMIT 1"));
        return row == null ? Optional.empty() : Optional.of(WalletPersistenceConverter.toWalletDomain(row));
    }

    @Override
    public Wallet save(Wallet wallet) {
        WalletAccountDO d = WalletPersistenceConverter.toWalletDO(wallet);
        mapper.insert(d);
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(Wallet wallet) {
        mapper.updateById(WalletPersistenceConverter.toWalletDO(wallet));
    }

}
