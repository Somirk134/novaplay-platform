package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.novaplay.module.companion.domain.enums.CompanionStatus;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.model.CompanionFactory;
import com.novaplay.module.companion.domain.model.vo.CompanionNo;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionCompanionDO;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionCompanionMapper;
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
class CompanionRepositoryImplTest {

    @Mock private CompanionCompanionMapper mapper;
    @InjectMocks private CompanionRepositoryImpl repository;

    private CompanionCompanionDO fullRow() {
        CompanionCompanionDO d = new CompanionCompanionDO();
        d.setId(1L);
        d.setUserId(100L);
        d.setCompanionNo("C001");
        d.setStatus("CERTIFIED");
        d.setCompanionLevel(1);
        d.setIsRecommended(false);
        d.setExtJson("{\"avatarUrl\":\"https://cdn/a.png\"}");
        return d;
    }

    @Test
    @DisplayName("findById maps domain aggregate")
    void findById() {
        when(mapper.selectById(1L)).thenReturn(fullRow());
        Optional<Companion> found = repository.findById(1L);
        assertThat(found).isPresent();
        assertThat(found.get().getStatus()).isEqualTo(CompanionStatus.CERTIFIED);
        assertThat(found.get().avatarUrl().value()).contains("a.png");
    }

    @Test
    @DisplayName("update projects aggregate to DO")
    void update() {
        Companion c = CompanionFactory.createPending(100L, CompanionNo.of("C001"));
        c.approve(java.time.LocalDateTime.now());
        Companion built = Companion.builder().id(1L).userId(c.getUserId())
                .companionNo(c.getCompanionNo()).status(c.getStatus())
                .companionLevel(1).recommended(false).certifiedAt(c.getCertifiedAt()).build();
        repository.update(built);
        ArgumentCaptor<CompanionCompanionDO> captor = ArgumentCaptor.forClass(CompanionCompanionDO.class);
        verify(mapper).updateById(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo("CERTIFIED");
    }
}
