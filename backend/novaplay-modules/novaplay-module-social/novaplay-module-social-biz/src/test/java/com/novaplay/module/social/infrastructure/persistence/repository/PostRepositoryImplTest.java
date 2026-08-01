package com.novaplay.module.social.infrastructure.persistence.repository;

import com.novaplay.module.social.domain.enums.PostStatus;
import com.novaplay.module.social.domain.model.Post;
import com.novaplay.module.social.domain.model.PostFactory;
import com.novaplay.module.social.domain.repository.TopicRelationRepository;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialPostDO;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialPostMapper;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialPostMediaMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostRepositoryImplTest {

    @Mock private SocialPostMapper postMapper;
    @Mock private SocialPostMediaMapper mediaMapper;
    @Mock private TopicRelationRepository topicRelationRepository;
    @InjectMocks private PostRepositoryImpl repository;

    private SocialPostDO row() {
        SocialPostDO d = new SocialPostDO();
        d.setId(1L); d.setAuthorId(10L); d.setContent("hello");
        d.setStatus(PostStatus.DRAFT.name()); d.setVisibility("PUBLIC");
        d.setAuditStatus("PENDING"); d.setLikeCount(0L); d.setCommentCount(0L);
        d.setFavoriteCount(0L); d.setShareCount(0L); d.setViewCount(0L);
        d.setIsDraft(1); d.setDeleted(0);
        return d;
    }

    @Test void findById() {
        when(postMapper.selectById(1L)).thenReturn(row());
        when(mediaMapper.selectList(any())).thenReturn(List.of());
        when(topicRelationRepository.findTopicIdsByPost(1L)).thenReturn(List.of());
        Optional<Post> found = repository.findById(1L);
        assertThat(found).isPresent();
        assertThat(found.get().getAuthorId()).isEqualTo(10L);
    }

    @Test void saveAndUpdate() {
        Post post = PostFactory.create(10L, "c", "PUBLIC", null, null, null, null, null, false);
        when(postMapper.insert(any(SocialPostDO.class))).thenAnswer(inv -> {
            SocialPostDO d = inv.getArgument(0);
            d.setId(99L);
            return 1;
        });
        when(postMapper.selectById(99L)).thenAnswer(inv -> {
            SocialPostDO d = row();
            d.setId(99L);
            return d;
        });
        when(mediaMapper.selectList(any())).thenReturn(List.of());
        when(topicRelationRepository.findTopicIdsByPost(anyLong())).thenReturn(List.of());
        Post saved = repository.save(post);
        assertThat(saved.getId()).isEqualTo(99L);
        Post existing = Post.builder().id(1L).authorId(10L).content(post.getContent())
                .status(post.getStatus()).visibility(post.getVisibility())
                .auditStatus(post.getAuditStatus()).relation(post.getRelation())
                .likeCount(0).commentCount(0).favoriteCount(0).shareCount(0).viewCount(0)
                .draft(true).deleted(false).media(List.of()).tags(List.of()).build();
        repository.update(existing);
        verify(postMapper).updateById(any(SocialPostDO.class));
    }

    @Test void countByAuthor() {
        when(postMapper.selectCount(any())).thenReturn(3L);
        assertThat(repository.countByAuthor(10L, PostStatus.PUBLISHED.name())).isEqualTo(3L);
    }
}
