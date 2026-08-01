package com.novaplay.module.wallet.infrastructure.persistence.repository;

import com.novaplay.module.wallet.domain.model.WalletBankAccount;
import com.novaplay.module.wallet.domain.repository.BankAccountRepository;
import com.novaplay.module.wallet.infrastructure.converter.WalletPersistenceConverter;
import com.novaplay.module.wallet.infrastructure.persistence.dataobject.WalletBankAccountDO;
import com.novaplay.module.wallet.infrastructure.persistence.mapper.WalletBankAccountMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class BankAccountRepositoryImpl implements BankAccountRepository {
    private final WalletBankAccountMapper mapper;
    @Override 
    public Optional<WalletBankAccount> findById(Long id) { var row = mapper.selectById(id); return row == null ? Optional.empty() : Optional.of(WalletPersistenceConverter.toBankAccountDomain(row)); }
    public List<WalletBankAccount> listByAccountId(Long accountId) { return mapper.selectList(Wrappers.lambdaQuery(WalletBankAccountDO.class).eq(WalletBankAccountDO::getAccountId, accountId)).stream().map(WalletPersistenceConverter::toBankAccountDomain).toList(); }

}
