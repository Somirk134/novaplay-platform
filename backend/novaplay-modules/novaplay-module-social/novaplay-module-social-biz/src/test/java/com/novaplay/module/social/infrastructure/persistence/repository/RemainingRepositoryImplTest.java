package com.novaplay.module.social.infrastructure.persistence.repository;

import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.infrastructure.persistence.dataobject.*;
import com.novaplay.module.social.infrastructure.persistence.mapper.*;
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
class RemainingRepositoryImplTest {

    @Mock private SocialPostCommentMapper commentMapper;
    @InjectMocks private CommentRepositoryImpl commentRepository;
    @Mock private SocialFavoriteMapper favoriteMapper;
    @InjectMocks private FavoriteRepositoryImpl favoriteRepository;
    @Mock private SocialTopicMapper topicMapper;
    @InjectMocks private TopicRepositoryImpl topicRepository;
    @Mock private SocialTopicRelationMapper topicRelationMapper;
    @InjectMocks private TopicRelationRepositoryImpl topicRelationRepository;

    @Test void commentRepository() {
        SocialPostCommentDO row = new SocialPostCommentDO();
        row.setId(1L); row.setPostId(10L); row.setUserId(2L); row.setContent("hi");
        row.setStatus("NORMAL"); row.setLikeCount(0L); row.setReplyCount(0L); row.setDeleted(0);
        when(commentMapper.selectById(1L)).thenReturn(row);
        assertThat(commentRepository.findById(1L)).isPresent();
        when(commentMapper.selectList(any())).thenReturn(List.of(row));
        assertThat(commentRepository.findByPost(10L, 0, 10)).hasSize(1);
        when(commentMapper.selectCount(any())).thenReturn(1L);
        assertThat(commentRepository.countByPost(10L)).isEqualTo(1L);
        Comment c = CommentFactory.create(10L, 2L, "hi", null, null, null);
        when(commentMapper.insert(any(SocialPostCommentDO.class))).thenAnswer(inv -> {
            SocialPostCommentDO d = inv.getArgument(0); d.setId(5L); return 1;
        });
        assertThat(commentRepository.save(c).getId()).isEqualTo(5L);
        commentRepository.update(c);
        verify(commentMapper).updateById(any(SocialPostCommentDO.class));
    }

    @Test void favoriteRepository() {
        SocialFavoriteDO row = new SocialFavoriteDO();
        row.setId(1L); row.setUserId(2L); row.setPostId(10L);
        row.setFavoritedAt(LocalDateTime.now()); row.setDeleted(0);
        when(favoriteMapper.selectOne(any())).thenReturn(row);
        assertThat(favoriteRepository.findByUserAndPost(2L, 10L)).isPresent();
        when(favoriteMapper.selectList(any())).thenReturn(List.of(row));
        assertThat(favoriteRepository.findByUser(2L, 0, 10)).hasSize(1);
        when(favoriteMapper.selectCount(any())).thenReturn(1L);
        assertThat(favoriteRepository.countByUser(2L)).isEqualTo(1L);
        Favorite fav = FavoriteFactory.create(2L, 10L, LocalDateTime.now());
        when(favoriteMapper.insert(any(SocialFavoriteDO.class))).thenAnswer(inv -> {
            SocialFavoriteDO d = inv.getArgument(0); d.setId(3L); return 1;
        });
        assertThat(favoriteRepository.save(fav).getId()).isEqualTo(3L);
    }

    @Test void topicRepository() {
        SocialTopicDO row = new SocialTopicDO();
        row.setId(1L); row.setTopicCode("T1"); row.setName("n"); row.setStatus("ONLINE");
        row.setHotFlag(0); row.setSortOrder(0); row.setPostCount(0L); row.setHeatScore(0L); row.setDeleted(0);
        when(topicMapper.selectById(1L)).thenReturn(row);
        assertThat(topicRepository.findById(1L)).isPresent();
        when(topicMapper.selectOne(any())).thenReturn(row);
        assertThat(topicRepository.findByCode("T1")).isPresent();
        when(topicMapper.selectCount(any())).thenReturn(1L);
        assertThat(topicRepository.existsByCode("T1")).isTrue();
        when(topicMapper.selectList(any())).thenReturn(List.of(row));
        assertThat(topicRepository.findHot(5)).hasSize(1);
        assertThat(topicRepository.findByStatus("ONLINE", 0, 10)).hasSize(1);
        when(topicMapper.selectCount(any())).thenReturn(1L);
        assertThat(topicRepository.countByStatus("ONLINE")).isEqualTo(1L);
        Topic topic = TopicFactory.create("T2", "n2", null, null, 0);
        when(topicMapper.insert(any(SocialTopicDO.class))).thenAnswer(inv -> {
            SocialTopicDO d = inv.getArgument(0); d.setId(2L); return 1;
        });
        assertThat(topicRepository.save(topic).getId()).isEqualTo(2L);
        topicRepository.update(topic);
        verify(topicMapper).updateById(any(SocialTopicDO.class));
    }

    @Test void topicRelationRepository() {
        when(topicRelationMapper.selectList(any())).thenReturn(List.of());
        assertThat(topicRelationRepository.findTopicIdsByPost(1L)).isEmpty();
        when(topicRelationMapper.selectList(any())).thenReturn(List.of(
                relationRow(1L, 5L), relationRow(2L, 5L)));
        assertThat(topicRelationRepository.findPostIdsByTopic(5L, 0, 10)).containsExactly(1L, 2L);
        when(topicRelationMapper.selectCount(any())).thenReturn(2L);
        assertThat(topicRelationRepository.countPostsByTopic(5L)).isEqualTo(2L);
        topicRelationRepository.replaceRelations(10L, List.of(5L, 6L));
        verify(topicRelationMapper).delete(any());
        verify(topicRelationMapper, times(2)).insert(any(SocialTopicRelationDO.class));
    }

    private SocialTopicRelationDO relationRow(Long postId, Long topicId) {
        SocialTopicRelationDO d = new SocialTopicRelationDO();
        d.setPostId(postId); d.setTopicId(topicId); d.setDeleted(0);
        return d;
    }
}
