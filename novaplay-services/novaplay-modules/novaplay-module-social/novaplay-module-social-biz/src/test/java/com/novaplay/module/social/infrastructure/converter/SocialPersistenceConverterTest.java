package com.novaplay.module.social.infrastructure.converter;

import com.novaplay.module.social.domain.enums.*;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.model.vo.*;
import com.novaplay.module.social.infrastructure.persistence.dataobject.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SocialPersistenceConverterTest {

    @Test void postRoundTrip() {
        Post post = PostFactory.create(1L, "hello", "PUBLIC", 2L, 3L, 4L,
                List.of(PostMedia.builder().mediaType(MediaType.IMAGE).mediaUrl("u").sortOrder(0)
                        .auditStatus(AuditStatus.PENDING).deleted(false).build()),
                List.of(5L), false);
        post = Post.builder().id(10L).authorId(1L).content(ContentBody.of("hello"))
                .status(PostStatus.PUBLISHED).visibility(Visibility.PUBLIC)
                .auditStatus(AuditStatus.APPROVED).relation(PostRelation.of(2L, 3L, 4L))
                .likeCount(1).commentCount(2).favoriteCount(3).shareCount(4).viewCount(5)
                .draft(false).deleted(false).media(List.of()).tags(List.of()).build();
        SocialPostDO d = SocialPersistenceConverter.toPostDO(post);
        assertEquals(10L, d.getId());
        Post mapped = SocialPersistenceConverter.toPost(d, List.of(), List.of());
        assertEquals(PostStatus.PUBLISHED, mapped.getStatus());
        assertNull(SocialPersistenceConverter.toPostDO(null));
        assertNull(SocialPersistenceConverter.toPost(null, null, null));
    }

    @Test void commentLikeFavoriteFollowTopicOutbox() {
        Comment c = CommentFactory.create(1L, 2L, "hi", null, null, null);
        SocialPostCommentDO cd = SocialPersistenceConverter.toCommentDO(c);
        assertEquals("hi", cd.getContent());
        assertEquals(c.getUserId(), SocialPersistenceConverter.toComment(cd).getUserId());

        Like like = LikeFactory.create(1L, "POST", 2L);
        SocialPostLikeDO ld = SocialPersistenceConverter.toLikeDO(like);
        assertEquals("POST", ld.getTargetType());

        Favorite fav = FavoriteFactory.create(1L, 2L, LocalDateTime.now());
        SocialFavoriteDO fd = SocialPersistenceConverter.toFavoriteDO(fav);
        assertEquals(2L, fd.getPostId());

        Follow follow = FollowFactory.create(1L, "USER", 2L, LocalDateTime.now());
        SocialFollowDO ffd = SocialPersistenceConverter.toFollowDO(follow);
        assertEquals("USER", ffd.getFollowType());

        Topic topic = TopicFactory.create("T", "n", "d", "c", 1);
        SocialTopicDO td = SocialPersistenceConverter.toTopicDO(topic);
        assertEquals("T", td.getTopicCode());

        FeedItem item = FeedItem.of(FeedType.LATEST, 0L, 1L, 2L, 100L, LocalDateTime.now());
        SocialFeedProjectionDO fed = SocialPersistenceConverter.toFeedDO(item);
        assertEquals("LATEST", fed.getFeedType());

        SocialOutboxEvent e = SocialOutboxEvent.builder().eventId("e1").eventType("PostCreated")
                .routingKey("social.post.created").payloadJson("{}").status(OutboxStatus.PENDING)
                .retryCount(0).build();
        SocialOutboxEventDO ed = SocialPersistenceConverter.toOutboxDO(e);
        assertEquals("e1", ed.getEventId());
        assertEquals(OutboxStatus.PENDING, SocialPersistenceConverter.toOutbox(ed).getStatus());
    }
}
