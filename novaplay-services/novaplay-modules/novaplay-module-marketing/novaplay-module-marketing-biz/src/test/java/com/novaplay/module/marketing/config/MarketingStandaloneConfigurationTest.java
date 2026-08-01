package com.novaplay.module.marketing.config;

import com.novaplay.module.marketing.api.MarketingApi;
import com.novaplay.module.marketing.api.MarketingQueryApi;
import com.novaplay.module.marketing.api.dto.ClaimCouponRequest;
import com.novaplay.module.marketing.api.dto.CreateCouponTemplateRequest;
import com.novaplay.module.marketing.api.dto.GetCheckInStatusQuery;
import com.novaplay.module.marketing.domain.repository.*;
import com.novaplay.module.marketing.infrastructure.api.StandaloneMarketingApiImpl;
import com.novaplay.module.marketing.infrastructure.api.StandaloneMarketingQueryApiImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MarketingStandaloneConfigurationTest {

    private final StandaloneMarketingPersistenceConfiguration config =
            new StandaloneMarketingPersistenceConfiguration();

    @Test
    @DisplayName("standalone no-op persistence beans load")
    void standaloneBeans() {
        assertThat(config.marketingCouponTemplateRepository()).isNotNull();
        assertThat(config.marketingCouponIssueRepository()).isNotNull();
        assertThat(config.marketingUserCouponRepository()).isNotNull();
        assertThat(config.marketingMembershipRepository()).isNotNull();
        assertThat(config.marketingGrowthLevelRepository()).isNotNull();
        assertThat(config.marketingUserGrowthRepository()).isNotNull();
        assertThat(config.marketingTaskRepository()).isNotNull();
        assertThat(config.marketingTaskRecordRepository()).isNotNull();
        assertThat(config.marketingCheckInRecordRepository()).isNotNull();
        assertThat(config.marketingInviteRecordRepository()).isNotNull();
        assertThat(config.marketingPointAccountRepository()).isNotNull();
        assertThat(config.marketingPointRecordRepository()).isNotNull();
        assertThat(config.marketingRewardRecordRepository()).isNotNull();
        assertThat(config.marketingStatisticsRepository()).isNotNull();
        assertThat(config.marketingOutboxRepository()).isNotNull();
    }

    @Test
    @DisplayName("standalone MarketingApi no-op")
    void standaloneMarketingApi() {
        MarketingApi marketingApi = new StandaloneMarketingApiImpl();
        CreateCouponTemplateRequest templateReq = new CreateCouponTemplateRequest();
        templateReq.setTemplateCode("T1");
        assertThat(marketingApi.createCouponTemplate(templateReq)).isEqualTo(0L);
        ClaimCouponRequest claimReq = new ClaimCouponRequest();
        assertThat(marketingApi.claimCoupon(claimReq)).isNotNull();
    }

    @Test
    @DisplayName("standalone MarketingQueryApi no-op")
    void standaloneMarketingQueryApi() {
        MarketingQueryApi queryApi = new StandaloneMarketingQueryApiImpl();
        assertThat(queryApi.listUserCoupons(null)).isEmpty();
        assertThat(queryApi.getCheckInStatus(new GetCheckInStatusQuery())).isNotNull();
        assertThat(queryApi.listMembershipLevels()).isEmpty();
    }
}
