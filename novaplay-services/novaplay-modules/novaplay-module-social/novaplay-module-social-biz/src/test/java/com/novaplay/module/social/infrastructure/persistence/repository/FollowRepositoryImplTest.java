package com.novaplay.module.social.infrastructure.persistence.repository;

import com.novaplay.module.social.domain.model.Follow;
import com.novaplay.module.social.domain.model.FollowFactory;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialFollowDO;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialFollowMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FollowRepositoryImplTest {

    @Mock private SocialFollowMapper mapper;
    @InjectMocks private FollowRepositoryImpl repository;

    private SocialFollowDO row() {
        SocialFollowDO d = new SocialFollowDO();
        d.setId(1L); d.setFollowerId(2L); d.setFollowType("USER");
        d.setFollowTargetId(3L); d.setIsMutual(0); d.setDeleted(0);
        d.setFollowedAt(LocalDateTime.now());
        return d;
    }

    @Test void findSaveUpdate() {
        when(mapper.selectById(1L)).thenReturn(row());
        assertThat(repository.findById(1L)).isPresent();
        when(mapper.selectOne(any())).thenReturn(row());
        assertThat(repository.findPair(2L, "USER", 3L)).isPresent();
        Follow follow = FollowFactory.create(2L, "USER", 3L, LocalDateTime.now());
        when(mapper.insert(any(SocialFollowDO.class))).thenAnswer(inv -> {
            SocialFollowDO d = inv.getArgument(0);
            d.setId(9L);
            return 1;
        });
        assertThat(repository.save(follow).getId()).isEqualTo(9L);
        repository.update(follow);
        verify(mapper).updateById(any(SocialFollowDO.class));
    }

    @Test void queries() {
        when(mapper.selectCount(any())).thenReturn(2L);
        assertThat(repository.exists(2L, "USER", 3L)).isTrue();
        assertThat(repository.countFollowers("USER", 3L)).isEqualTo(2L);
        assertThat(repository.countFollowing(2L, "USER")).isEqualTo(2L);
        when(mapper.selectList(any())).thenReturn(List.of(row()));
        assertThat(repository.findFollowers("USER", 3L, 0, 10)).hasSize(1);
        assertThat(repository.findFollowing(2L, null, 0, 10)).hasSize(1);
    }
}
