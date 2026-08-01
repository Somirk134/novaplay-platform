package com.novaplay.module.studio.infrastructure.persistence.repository;

import com.novaplay.module.studio.domain.enums.StudioStatus;
import com.novaplay.module.studio.domain.model.Studio;
import com.novaplay.module.studio.domain.model.StudioFactory;
import com.novaplay.module.studio.domain.model.vo.StudioName;
import com.novaplay.module.studio.domain.model.vo.StudioNo;
import com.novaplay.module.studio.infrastructure.persistence.dataobject.StudioStudioDO;
import com.novaplay.module.studio.infrastructure.persistence.mapper.StudioStudioMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudioRepositoryImplTest {

    @Mock private StudioStudioMapper mapper;
    @InjectMocks private StudioRepositoryImpl repository;

    private StudioStudioDO fullRow() {
        StudioStudioDO d = new StudioStudioDO();
        d.setId(1L);
        d.setOwnerId(100L);
        d.setStudioNo("S001");
        d.setStudioName("测试工作室");
        d.setStatus("ACTIVE");
        d.setLevel(1);
        d.setMemberCount(1);
        d.setRemark("{\"coverUrl\":\"https://cdn/c.png\",\"notice\":\"hi\"}");
        return d;
    }

    @Test
    @DisplayName("findById maps domain aggregate")
    void findById() {
        when(mapper.selectById(1L)).thenReturn(fullRow());
        Optional<Studio> found = repository.findById(1L);
        assertThat(found).isPresent();
        assertThat(found.get().getStatus()).isEqualTo(StudioStatus.ACTIVE);
        assertThat(found.get().coverUrl().value()).contains("c.png");
    }

    @Test
    @DisplayName("update projects aggregate to DO")
    void update() {
        Studio s = StudioFactory.createPending(100L, StudioNo.of("S001"), StudioName.ofNullable("测试"));
        s.approve(java.time.LocalDateTime.now());
        Studio built = Studio.builder().id(1L).ownerId(s.getOwnerId())
                .studioNo(s.getStudioNo()).studioName(s.getStudioName())
                .status(s.getStatus()).level(1).memberCount(0).build();
        repository.update(built);
        ArgumentCaptor<StudioStudioDO> captor = ArgumentCaptor.forClass(StudioStudioDO.class);
        verify(mapper).updateById(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo("ACTIVE");
    }
}
