package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.Banner;
import com.novaplay.module.operation.domain.repository.BannerRepository;
import com.novaplay.module.operation.domain.service.BannerDomainService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BannerApplicationServiceTest {
    @Mock private BannerRepository bannerRepository;
    @Mock private BannerDomainService bannerDomainService;
    @Mock private OperationCacheGateway cacheGateway;
    @Mock private OutboxApplicationService outboxService;
    @Mock private DomainEventPublisher eventPublisher;
    private BannerApplicationService service;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        service = new BannerApplicationService(bannerRepository, bannerDomainService,
                cacheGateway, outboxService, eventPublisher);
    }

    @Test
    @DisplayName("createBanner saves and evicts cache")
    void create() {
        CreateBannerCommand cmd = new CreateBannerCommand();
        cmd.setSlotCode("HOME");
        cmd.setTitle("t");
        cmd.setImageUrl("img");
        TimeWindowDTO tw = new TimeWindowDTO();
        tw.setStartAt(LocalDateTime.now().minusDays(1));
        tw.setEndAt(LocalDateTime.now().plusDays(1));
        cmd.setTimeWindow(tw);
        when(bannerRepository.save(any())).thenAnswer(inv -> {
            Banner b = inv.getArgument(0);
            return Banner.builder()
                    .id(1L)
                    .slotCode(b.getSlotCode())
                    .title(b.getTitle())
                    .imageUrl(b.getImageUrl())
                    .linkTarget(b.getLinkTarget())
                    .sortOrder(b.getSortOrder())
                    .timeWindow(b.getTimeWindow())
                    .status(b.getStatus())
                    .deleted(false)
                    .build();
        });
        service.create(cmd);
        verify(cacheGateway).evictBanner("HOME");
        verify(outboxService).enqueue(any(), any(), any());
    }
}
