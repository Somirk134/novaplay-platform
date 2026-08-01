package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.novaplay.module.operation.domain.model.Banner;
import com.novaplay.module.operation.domain.model.BannerFactory;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.BannerDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.BannerMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BannerRepositoryImplTest {
    @Mock private BannerMapper mapper;
    private BannerRepositoryImpl repository;

    @org.junit.jupiter.api.BeforeEach
    void setUp() { repository = new BannerRepositoryImpl(mapper); }

    @Test
    @DisplayName("save inserts banner")
    void save() {
        Banner banner = BannerFactory.create("HOME", "t", "img", "NONE", null,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1), 0);
        repository.save(banner);
        ArgumentCaptor<BannerDO> captor = ArgumentCaptor.forClass(BannerDO.class);
        verify(mapper).insert(captor.capture());
        assertThat(captor.getValue().getSlotCode()).isEqualTo("HOME");
    }
}
