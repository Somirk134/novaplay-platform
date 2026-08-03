package com.novaplay.module.wallet.infrastructure.persistence.repository;

import com.novaplay.module.wallet.domain.model.WalletWithdraw;
import com.novaplay.module.wallet.domain.repository.WithdrawRepository;
import com.novaplay.module.wallet.domain.repository.WithdrawSearchCriteria;
import com.novaplay.module.wallet.infrastructure.converter.WalletPersistenceConverter;
import com.novaplay.module.wallet.infrastructure.persistence.dataobject.WalletWithdrawDO;
import com.novaplay.module.wallet.infrastructure.persistence.mapper.WalletWithdrawMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class WithdrawRepositoryImpl implements WithdrawRepository {
    private final WalletWithdrawMapper mapper;
    @Override 
    public Optional<WalletWithdraw> findById(Long id) { var row = mapper.selectById(id); return row == null ? Optional.empty() : Optional.of(WalletPersistenceConverter.toWithdrawDomain(row)); }
    public Optional<WalletWithdraw> findByWithdrawNo(String withdrawNo) { var row = mapper.selectOne(Wrappers.lambdaQuery(WalletWithdrawDO.class).eq(WalletWithdrawDO::getWithdrawNo, withdrawNo).last("LIMIT 1")); return row == null ? Optional.empty() : Optional.of(WalletPersistenceConverter.toWithdrawDomain(row)); }
    public List<WalletWithdraw> search(WithdrawSearchCriteria criteria, int offset, int limit) {
        var wrapper = Wrappers.lambdaQuery(WalletWithdrawDO.class)
                .like(criteria.getWithdrawNo() != null && !criteria.getWithdrawNo().isBlank(), WalletWithdrawDO::getWithdrawNo, criteria.getWithdrawNo())
                .eq(criteria.getAccountId() != null, WalletWithdrawDO::getAccountId, criteria.getAccountId())
                .eq(criteria.getStatus() != null, WalletWithdrawDO::getStatus, criteria.getStatus() == null ? null : criteria.getStatus().name())
                .eq(criteria.getAuditStatus() != null, WalletWithdrawDO::getAuditStatus, criteria.getAuditStatus() == null ? null : criteria.getAuditStatus().name())
                .orderByDesc(WalletWithdrawDO::getId)
                .last("LIMIT " + offset + "," + limit);
        return mapper.selectList(wrapper).stream().map(WalletPersistenceConverter::toWithdrawDomain).toList();
    }
    public long count(WithdrawSearchCriteria criteria) {
        var wrapper = Wrappers.lambdaQuery(WalletWithdrawDO.class)
                .like(criteria.getWithdrawNo() != null && !criteria.getWithdrawNo().isBlank(), WalletWithdrawDO::getWithdrawNo, criteria.getWithdrawNo())
                .eq(criteria.getAccountId() != null, WalletWithdrawDO::getAccountId, criteria.getAccountId())
                .eq(criteria.getStatus() != null, WalletWithdrawDO::getStatus, criteria.getStatus() == null ? null : criteria.getStatus().name())
                .eq(criteria.getAuditStatus() != null, WalletWithdrawDO::getAuditStatus, criteria.getAuditStatus() == null ? null : criteria.getAuditStatus().name());
        return mapper.selectCount(wrapper);
    }
    public WalletWithdraw save(WalletWithdraw withdraw) { var d = WalletPersistenceConverter.toWithdrawDO(withdraw); mapper.insert(d); return WalletPersistenceConverter.toWithdrawDomain(mapper.selectById(d.getId())); }
    public void update(WalletWithdraw withdraw) { mapper.updateById(WalletPersistenceConverter.toWithdrawDO(withdraw)); }

}
