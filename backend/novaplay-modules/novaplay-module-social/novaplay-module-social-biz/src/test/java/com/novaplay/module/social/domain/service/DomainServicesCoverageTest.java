package com.novaplay.module.social.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DomainServicesCoverageTest {
    @Mock PostRepository postRepository;
    @Mock CommentRepository commentRepository;
    @Mock LikeRepository likeRepository;
    @Mock FavoriteRepository favoriteRepository;
    @Mock FollowRepository followRepository;
    @Mock TopicRepository topicRepository;

    @Test void requireAndFind() {
        assertThrows(BusinessException.class, () -> new PostDomainService(postRepository).require(1L));
        Post p = PostFactory.create(1L, "c", "PUBLIC", null, null, null, null, null, false);
        when(postRepository.findById(2L)).thenReturn(Optional.of(p));
        assertSame(p, new PostDomainService(postRepository).require(2L));
        assertTrue(new PostDomainService(postRepository).find(2L).isPresent());

        assertThrows(BusinessException.class, () -> new CommentDomainService(commentRepository).require(1L));
        assertThrows(BusinessException.class, () -> new LikeDomainService(likeRepository).require(1L));
        assertThrows(BusinessException.class, () -> new FavoriteDomainService(favoriteRepository).require(1L));
        assertThrows(BusinessException.class, () -> new FollowDomainService(followRepository).require(1L));
        assertThrows(BusinessException.class, () -> new TopicDomainService(topicRepository).require(1L));
    }
}
