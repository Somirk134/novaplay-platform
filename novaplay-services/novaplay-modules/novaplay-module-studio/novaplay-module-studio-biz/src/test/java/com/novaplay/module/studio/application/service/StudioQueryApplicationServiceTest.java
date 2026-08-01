package com.novaplay.module.studio.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.studio.application.dto.StudioDetailDTO;
import com.novaplay.module.studio.application.query.StudioDetailQuery;
import com.novaplay.module.studio.domain.gateway.UserGateway;
import com.novaplay.module.studio.domain.model.Studio;
import com.novaplay.module.studio.domain.model.StudioFactory;
import com.novaplay.module.studio.domain.model.vo.StudioName;
import com.novaplay.module.studio.domain.model.vo.StudioNo;
import com.novaplay.module.studio.domain.repository.StudioMemberRepository;
import com.novaplay.module.studio.domain.repository.StudioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudioQueryApplicationServiceTest {

    @Mock private StudioRepository studioRepository;
    @Mock private StudioMemberRepository memberRepository;
    @Mock private UserGateway userGateway;
    @Mock private CacheService cacheService;

    @InjectMocks
    private StudioQueryApplicationService service;

    @Test
    @DisplayName("getDetail loads from repository and caches")
    void getDetail() {
        Studio studio = StudioFactory.createPending(1L, StudioNo.of("S001"), StudioName.ofNullable("测试"));
        studio.approve(java.time.LocalDateTime.now());
        when(cacheService.get(any(), eq(StudioDetailDTO.class))).thenReturn(Optional.empty());
        when(studioRepository.findById(1L)).thenReturn(Optional.of(
                Studio.builder().id(1L).ownerId(1L).studioNo(studio.getStudioNo())
                        .studioName(studio.getStudioName()).status(studio.getStatus())
                        .level(1).memberCount(0).build()));
        when(memberRepository.findByStudioId(1L)).thenReturn(java.util.List.of());

        StudioDetailQuery query = new StudioDetailQuery();
        query.setStudioId(1L);
        StudioDetailDTO dto = service.getDetail(query);
        assertThat(dto.getStudioNo()).isEqualTo("S001");
        verify(cacheService, org.mockito.Mockito.atLeastOnce()).set(any(), any(), any());
    }
}
