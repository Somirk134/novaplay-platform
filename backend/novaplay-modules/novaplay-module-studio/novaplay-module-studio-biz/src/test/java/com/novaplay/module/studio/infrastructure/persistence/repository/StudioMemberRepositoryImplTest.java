package com.novaplay.module.studio.infrastructure.persistence.repository;

import com.novaplay.module.studio.domain.enums.MemberRole;
import com.novaplay.module.studio.domain.enums.MemberStatus;
import com.novaplay.module.studio.domain.model.StudioMember;
import com.novaplay.module.studio.infrastructure.persistence.dataobject.StudioMemberDO;
import com.novaplay.module.studio.infrastructure.persistence.mapper.StudioMemberMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudioMemberRepositoryImplTest {

    @Mock private StudioMemberMapper mapper;
    @InjectMocks private StudioMemberRepositoryImpl repository;

    @Test
    @DisplayName("findByStudioIdAndCompanionId maps member")
    void findMember() {
        StudioMemberDO d = new StudioMemberDO();
        d.setId(1L);
        d.setStudioId(10L);
        d.setCompanionId(100L);
        d.setUserId(1000L);
        d.setRole("MEMBER");
        d.setStatus("ACTIVE");
        d.setRemark("{\"sortOrder\":3}");
        when(mapper.selectOne(org.mockito.ArgumentMatchers.any())).thenReturn(d);
        Optional<StudioMember> found = repository.findByStudioIdAndCompanionId(10L, 100L);
        assertThat(found).isPresent();
        assertThat(found.get().getRole()).isEqualTo(MemberRole.MEMBER);
        assertThat(found.get().sortOrder()).isEqualTo(3);
    }

    @Test
    @DisplayName("update projects member to DO")
    void update() {
        StudioMember member = StudioMember.join(10L, 100L, 1000L, MemberRole.MEMBER, 0, LocalDateTime.now());
        member.updateSortOrder(2);
        StudioMember built = StudioMember.builder().id(1L).studioId(member.getStudioId())
                .companionId(member.getCompanionId()).userId(member.getUserId())
                .role(member.getRole()).shareRatio(0).status(member.getStatus())
                .joinedAt(member.getJoinedAt()).extRemark(member.getExtRemark()).build();
        repository.update(built);
        ArgumentCaptor<StudioMemberDO> captor = ArgumentCaptor.forClass(StudioMemberDO.class);
        verify(mapper).updateById(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(MemberStatus.ACTIVE.name());
    }
}
