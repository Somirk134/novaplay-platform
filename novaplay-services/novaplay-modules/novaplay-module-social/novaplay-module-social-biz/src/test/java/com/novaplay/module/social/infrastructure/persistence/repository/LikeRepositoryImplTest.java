package com.novaplay.module.social.infrastructure.persistence.repository;

import com.novaplay.module.social.domain.model.Like;
import com.novaplay.module.social.domain.model.LikeFactory;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialPostLikeDO;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialPostLikeMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LikeRepositoryImplTest {

    @Mock private SocialPostLikeMapper mapper;
    @InjectMocks private LikeRepositoryImpl repository;

    @Test void findAndSave() {
        SocialPostLikeDO row = new SocialPostLikeDO();
        row.setId(1L); row.setUserId(2L); row.setTargetType("POST");
        row.setTargetId(10L); row.setStatus(1); row.setDeleted(0);
        when(mapper.selectById(1L)).thenReturn(row);
        Optional<Like> found = repository.findById(1L);
        assertThat(found).isPresent();
        Like like = LikeFactory.create(2L, "POST", 10L);
        when(mapper.insert(any(SocialPostLikeDO.class))).thenAnswer(inv -> {
            SocialPostLikeDO d = inv.getArgument(0);
            d.setId(5L);
            return 1;
        });
        Like saved = repository.save(like);
        assertThat(saved.getId()).isEqualTo(5L);
    }

    @Test void existsAndCount() {
        when(mapper.selectCount(any())).thenReturn(2L);
        assertThat(repository.existsActive(2L, "POST", 10L)).isTrue();
        assertThat(repository.countByTarget("POST", 10L)).isEqualTo(2L);
    }
}
