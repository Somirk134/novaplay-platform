package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.novaplay.module.marketing.domain.enums.CouponStatus;
import com.novaplay.module.marketing.domain.model.UserCoupon;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.UserCouponDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.UserCouponMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserCouponRepositoryImplTest {

    @Mock private UserCouponMapper mapper;
    @InjectMocks private UserCouponRepositoryImpl repository;

    @Test void userCouponOps() {
        UserCouponDO row = new UserCouponDO();
        row.setId(1L);
        row.setUserId(1L);
        row.setTemplateId(1L);
        row.setIssueId(1L);
        row.setCouponCode("CU001");
        row.setStatus(CouponStatus.AVAILABLE.name());
        row.setDeleted(0);
        when(mapper.selectById(1L)).thenReturn(row);
        assertThat(repository.findById(1L)).isPresent();

        when(mapper.selectOne(any())).thenReturn(row);
        assertThat(repository.findByCode("CU001")).isPresent();
        assertThat(repository.findByRedeemIdempotentKey("k1")).isPresent();

        when(mapper.selectCount(any())).thenReturn(2L);
        assertThat(repository.countByUserAndIssue(1L, 1L)).isEqualTo(2L);
        assertThat(repository.countByUserId(1L, CouponStatus.AVAILABLE.name())).isEqualTo(2L);

        when(mapper.selectList(any())).thenReturn(List.of(row));
        assertThat(repository.findByUserId(1L, null, 0, 20)).hasSize(1);

        UserCoupon coupon = UserCoupon.builder().userId(1L).templateId(1L).issueId(1L)
                .couponCode("CU002").status(CouponStatus.AVAILABLE)
                .claimedAt(LocalDateTime.now()).expireAt(LocalDateTime.now().plusDays(7)).build();
        when(mapper.insert(any(UserCouponDO.class))).thenAnswer(inv -> {
            UserCouponDO d = inv.getArgument(0);
            d.setId(2L);
            return 1;
        });
        assertThat(repository.save(coupon).getId()).isEqualTo(2L);
        repository.update(coupon);
        verify(mapper).updateById(any(UserCouponDO.class));
    }
}
