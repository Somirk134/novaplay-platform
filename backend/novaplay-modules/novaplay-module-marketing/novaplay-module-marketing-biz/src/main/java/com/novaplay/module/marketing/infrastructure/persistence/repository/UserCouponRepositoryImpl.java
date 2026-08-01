package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.UserCouponRepository;
import com.novaplay.module.marketing.infrastructure.converter.MarketingPersistenceConverter;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.UserCouponDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.UserCouponMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class UserCouponRepositoryImpl implements UserCouponRepository {
    private final UserCouponMapper mapper;

    @Override public Optional<UserCoupon> findById(Long id) {
        return Optional.ofNullable(MarketingPersistenceConverter.toUserCoupon(mapper.selectById(id)));
    }
    @Override public Optional<UserCoupon> findByCode(String couponCode) {
        return Optional.ofNullable(MarketingPersistenceConverter.toUserCoupon(mapper.selectOne(
                Wrappers.lambdaQuery(UserCouponDO.class).eq(UserCouponDO::getCouponCode, couponCode)
                        .eq(UserCouponDO::getDeleted, 0).last("LIMIT 1"))));
    }
    @Override public Optional<UserCoupon> findByRedeemIdempotentKey(String idempotentKey) {
        return Optional.ofNullable(MarketingPersistenceConverter.toUserCoupon(mapper.selectOne(
                Wrappers.lambdaQuery(UserCouponDO.class).eq(UserCouponDO::getRedeemIdempotentKey, idempotentKey)
                        .last("LIMIT 1"))));
    }
    @Override public long countByUserAndIssue(Long userId, Long issueId) {
        return mapper.selectCount(Wrappers.lambdaQuery(UserCouponDO.class)
                .eq(UserCouponDO::getUserId, userId).eq(UserCouponDO::getIssueId, issueId)
                .eq(UserCouponDO::getDeleted, 0));
    }
    @Override public long countByUserId(Long userId, String status) {
        var q = Wrappers.lambdaQuery(UserCouponDO.class).eq(UserCouponDO::getUserId, userId)
                .eq(UserCouponDO::getDeleted, 0);
        if (status != null) q.eq(UserCouponDO::getStatus, status);
        return mapper.selectCount(q);
    }
    @Override public List<UserCoupon> findByUserId(Long userId, String status, int offset, int limit) {
        var q = Wrappers.lambdaQuery(UserCouponDO.class).eq(UserCouponDO::getUserId, userId)
                .eq(UserCouponDO::getDeleted, 0);
        if (status != null) q.eq(UserCouponDO::getStatus, status);
        q.orderByDesc(UserCouponDO::getClaimedAt).last("LIMIT " + offset + "," + limit);
        return mapper.selectList(q).stream().map(MarketingPersistenceConverter::toUserCoupon).toList();
    }
    @Override public UserCoupon save(UserCoupon userCoupon) {
        UserCouponDO row = MarketingPersistenceConverter.toUserCouponDO(userCoupon);
        mapper.insert(row);
        return MarketingPersistenceConverter.toUserCoupon(row);
    }
    @Override public void update(UserCoupon userCoupon) {
        mapper.updateById(MarketingPersistenceConverter.toUserCouponDO(userCoupon));
    }

}
