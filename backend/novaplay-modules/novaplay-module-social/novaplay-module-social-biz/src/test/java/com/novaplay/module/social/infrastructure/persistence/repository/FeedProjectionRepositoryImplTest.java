package com.novaplay.module.social.infrastructure.persistence.repository;

import com.novaplay.module.social.domain.enums.FeedType;
import com.novaplay.module.social.domain.model.FeedItem;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialFeedProjectionDO;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialFeedProjectionMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeedProjectionRepositoryImplTest {

    @Mock private SocialFeedProjectionMapper mapper;
    @InjectMocks private FeedProjectionRepositoryImpl repository;

    private SocialFeedProjectionDO row() {
        SocialFeedProjectionDO row = new SocialFeedProjectionDO();
        row.setId(1L); row.setFeedType("LATEST"); row.setOwnerId(0L);
        row.setPostId(10L); row.setAuthorId(2L); row.setScore(100L);
        row.setPublishedAt(LocalDateTime.now()); row.setDeleted(0);
        return row;
    }

    @Test void feedOps() {
        when(mapper.selectList(any())).thenReturn(List.of(row()));
        assertThat(repository.findFeed("LATEST", 0L, null, 20)).hasSize(1);
        assertThat(repository.findFeed("LATEST", 0L, 50L, 20)).hasSize(1);

        FeedItem item = FeedItem.of(FeedType.LATEST, 0L, 10L, 2L, 200L, LocalDateTime.now());
        when(mapper.selectOne(any())).thenReturn(null);
        when(mapper.insert(any(SocialFeedProjectionDO.class))).thenAnswer(inv -> {
            SocialFeedProjectionDO d = inv.getArgument(0);
            d.setId(2L);
            return 1;
        });
        assertThat(repository.upsert(item).getId()).isEqualTo(2L);

        when(mapper.selectOne(any())).thenReturn(row());
        assertThat(repository.upsert(item).getPostId()).isEqualTo(10L);
        assertThat(repository.findByKey("LATEST", 0L, 10L)).isPresent();

        repository.deleteByKey("LATEST", 0L, 10L);
        verify(mapper, atLeastOnce()).updateById(any(SocialFeedProjectionDO.class));

        when(mapper.selectList(any())).thenReturn(List.of(row()));
        repository.deleteByPost(10L);
        verify(mapper, atLeast(2)).updateById(any(SocialFeedProjectionDO.class));
    }
}
