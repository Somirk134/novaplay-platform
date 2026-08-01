package com.novaplay.module.social.application.assembler;

import com.novaplay.module.social.api.dto.PostMediaDTO;
import com.novaplay.module.social.domain.enums.*;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.model.vo.ContentBody;
import com.novaplay.module.social.domain.model.vo.FollowTarget;
import com.novaplay.module.social.domain.model.vo.SortOrder;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SocialAssemblerCoverageTest {
    @Test void assembleAll() {
        Post post = PostFactory.create(1L, "c", "PUBLIC", 1L, 2L, 3L, List.of(
                PostMedia.builder().id(1L).mediaType(MediaType.IMAGE).mediaUrl("u").sortOrder(0)
                        .auditStatus(AuditStatus.PENDING).deleted(false).build()), List.of(9L), false);
        assertNotNull(SocialAssembler.toPostDTO(post));
        assertNotNull(SocialAssembler.toSummary(post));
        assertNull(SocialAssembler.toPostDTO(null));
        Comment c = Comment.builder().id(1L).postId(1L).userId(2L).content(ContentBody.of("x"))
                .status(CommentStatus.NORMAL).likeCount(0).replyCount(0).deleted(false).build();
        assertNotNull(SocialAssembler.toCommentDTO(c));
        FeedItem f = FeedItem.of(FeedType.MY, 1L, 2L, 1L, 1L, LocalDateTime.now());
        assertNotNull(SocialAssembler.toFeedDTO(f));
        Topic t = TopicFactory.create("T", "n", null, null, 0);
        assertNotNull(SocialAssembler.toTopicDTO(t));
        Follow follow = Follow.builder().followerId(1L).target(FollowTarget.of("USER", 2L))
                .mutual(false).followedAt(LocalDateTime.now()).deleted(false).build();
        assertNotNull(SocialAssembler.toFollowerDTO(follow));
        assertNotNull(SocialAssembler.toFollowingDTO(follow));
        PostMediaDTO md = new PostMediaDTO(); md.setMediaType("IMAGE"); md.setMediaUrl("u"); md.setSortOrder(1);
        assertEquals(1, SocialAssembler.toMedia(List.of(md)).size());
        assertTrue(SocialAssembler.toMedia(null).isEmpty());
    }
}
