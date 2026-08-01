package com.novaplay.module.marketing.config;

import com.novaplay.module.marketing.domain.repository.*;
import com.novaplay.module.marketing.domain.service.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@ComponentScan(basePackages = "com.novaplay.module.marketing")
public class MarketingModuleConfiguration {

    @Bean @Profile("!standalone") @ConditionalOnBean(CouponTemplateRepository.class)
    public CouponDomainService couponDomainService(CouponTemplateRepository templateRepository,
                                                   CouponIssueRepository issueRepository,
                                                   UserCouponRepository userCouponRepository) {
        return new CouponDomainService(templateRepository, issueRepository, userCouponRepository);
    }

    @Bean @Profile("!standalone") @ConditionalOnBean(MembershipRepository.class)
    public MembershipDomainService membershipDomainService(MembershipRepository repository) {
        return new MembershipDomainService(repository);
    }

    @Bean @Profile("!standalone") @ConditionalOnBean(TaskRepository.class)
    public TaskDomainService taskDomainService(TaskRepository taskRepository,
                                               TaskRecordRepository taskRecordRepository) {
        return new TaskDomainService(taskRepository, taskRecordRepository);
    }

    @Bean @Profile("!standalone") @ConditionalOnBean(CheckInRecordRepository.class)
    public CheckInDomainService checkInDomainService(CheckInRecordRepository repository) {
        return new CheckInDomainService(repository);
    }

    @Bean @Profile("!standalone") @ConditionalOnBean(InviteRecordRepository.class)
    public InviteDomainService inviteDomainService(InviteRecordRepository repository) {
        return new InviteDomainService(repository);
    }

    @Bean @Profile("!standalone") @ConditionalOnBean(PointAccountRepository.class)
    public PointDomainService pointDomainService(PointAccountRepository accountRepository,
                                                 PointRecordRepository recordRepository) {
        return new PointDomainService(accountRepository, recordRepository);
    }

    @Bean @Profile("!standalone") @ConditionalOnBean(GrowthLevelRepository.class)
    public GrowthDomainService growthDomainService(GrowthLevelRepository levelRepository,
                                                   UserGrowthRepository userGrowthRepository) {
        return new GrowthDomainService(levelRepository, userGrowthRepository);
    }

    @Bean @Profile("!standalone") @ConditionalOnBean(RewardRecordRepository.class)
    public RewardDomainService rewardDomainService(RewardRecordRepository repository) {
        return new RewardDomainService(repository);
    }
}
