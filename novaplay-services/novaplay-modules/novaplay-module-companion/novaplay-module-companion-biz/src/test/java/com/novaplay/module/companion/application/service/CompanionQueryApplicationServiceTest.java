package com.novaplay.module.companion.application.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.application.query.CompanionDetailQuery;
import com.novaplay.module.companion.domain.enums.CompanionStatus;
import com.novaplay.module.companion.domain.gateway.SocialStatisticsGateway;
import com.novaplay.module.companion.domain.gateway.UserGateway;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.model.vo.CompanionNo;
import com.novaplay.module.companion.domain.repository.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanionQueryApplicationServiceTest {

    @Mock private CompanionRepository companionRepository;
    @Mock private CompanionStatisticsRepository statisticsRepository;
    @Mock private OnlineStatusRepository onlineStatusRepository;
    @Mock private AcceptStatusRepository acceptStatusRepository;
    @Mock private CompanionGameRepository gameRepository;
    @Mock private CompanionServiceRepository serviceRepository;
    @Mock private CompanionTagRepository tagRepository;
    @Mock private UserGateway userGateway;
    @Mock private SocialStatisticsGateway socialStatisticsGateway;

    @InjectMocks
    private CompanionQueryApplicationService service;

    @Test
    @DisplayName("getDetail returns companion info")
    void getDetail() {
        Companion c = Companion.builder().id(1L).userId(100L)
                .companionNo(CompanionNo.of("C001")).status(CompanionStatus.CERTIFIED)
                .companionLevel(1).recommended(false).build();
        when(companionRepository.findById(1L)).thenReturn(Optional.of(c));
        CompanionDetailQuery query = new CompanionDetailQuery();
        query.setCompanionId(1L);
        assertThat(service.getDetail(query).getCompanionNo()).isEqualTo("C001");
    }

    @Test
    @DisplayName("getDetail throws when not found")
    void notFound() {
        when(companionRepository.findById(99L)).thenReturn(Optional.empty());
        CompanionDetailQuery query = new CompanionDetailQuery();
        query.setCompanionId(99L);
        assertThrows(BusinessException.class, () -> service.getDetail(query));
    }
}
