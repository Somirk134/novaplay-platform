package com.novaplay.module.social.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.*;
import com.novaplay.module.social.domain.model.vo.*;
import com.novaplay.module.social.domain.service.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DomainAggregatesCoverageTest {

    @Test void postLifecycle() {
        Post post = PostFactory.create(1L, "hello", "PUBLIC", 2L, 3L, 4L, List.of(
                PostMedia.builder().mediaType(MediaType.IMAGE).mediaUrl("u").sortOrder(0)
                        .auditStatus(AuditStatus.PENDING).deleted(false).build()), List.of(9L), true);
        assertEquals(PostStatus.PENDING_AUDIT, post.getStatus());
        post.publish(LocalDateTime.now());
        assertTrue(PostSpecification.canEnterFeed(post));
        assertTrue(PostSpecification.isOwner(post, 1L));
        post.update(ContentBody.of("upd"), Visibility.FOLLOWERS, PostRelation.of(1L, null, null), "c");
        post.attachMedia(List.of());
        post.bindTopics(List.of(1L, 2L));
        post.increaseLike(); post.decreaseLike(); post.increaseComment(); post.decreaseComment();
        post.increaseFavorite(); post.decreaseFavorite();
        post.hide();
        Post draft = PostFactory.create(1L, "d", null, null, null, null, null, null, false);
        draft.submitAudit();
        draft.publish(LocalDateTime.now());
        draft.delete();
        assertThrows(BusinessException.class, () -> draft.update(ContentBody.of("x"), null, null, null));
        Post p2 = PostFactory.create(1L, "x", "PUBLIC", null, null, null, null, null, false);
        p2.delete();
        assertThrows(BusinessException.class, p2::hide);
        assertThrows(BusinessException.class, () -> ContentBody.of(" "));
        assertEquals(0, SortOrder.of(null).getValue());
        assertEquals(Visibility.PUBLIC, Visibility.from(null));
        assertEquals(PostStatus.DRAFT, PostStatus.from(null));
    }

    @Test void commentLikeFavoriteFollowTopicFeedOutbox() {
        Comment c = CommentFactory.create(1L, 2L, "hi", null, null, null);
        assertTrue(CommentSpecification.isActive(c));
        Comment reply = CommentFactory.create(1L, 3L, "r", c.getId() == null ? 10L : c.getId(), null, 2L);
        assertNotNull(Comment.builder().id(1L).postId(1L).userId(2L).content(ContentBody.of("x"))
                .parentId(10L).rootId(10L).status(CommentStatus.NORMAL).likeCount(0).replyCount(0).deleted(false).build().asReply());
        c.increaseLike(); c.decreaseLike(); c.increaseReply(); c.decreaseReply(); c.hide();
        Comment del = CommentFactory.create(1L, 2L, "d", null, null, null);
        del.delete();
        assertThrows(BusinessException.class, del::delete);

        Like like = LikeFactory.create(1L, "POST", 2L);
        assertTrue(LikeSpecification.isActive(like));
        like.unlike(); like.like();
        assertThrows(BusinessException.class, () -> TargetRef.of("X", 1L));
        assertThrows(BusinessException.class, () -> TargetRef.of("POST", null));

        Favorite fav = FavoriteFactory.create(1L, 2L, LocalDateTime.now());
        fav.cancel(); fav.restore(LocalDateTime.now());

        Follow follow = FollowFactory.create(1L, "USER", 2L, LocalDateTime.now());
        assertTrue(FollowSpecification.isActive(follow));
        follow.markMutual(true); follow.unfollow(); follow.restore(LocalDateTime.now());
        assertThrows(BusinessException.class, () -> FollowTarget.of("BAD", 1L));

        Topic topic = TopicFactory.create("T1", "n", "d", "c", 1);
        assertTrue(TopicSpecification.isOnline(topic));
        topic.update("n2", "d2", "c2", SortOrder.of(2));
        topic.markHot(true, SortOrder.of(0));
        topic.increasePostCount(); topic.decreasePostCount(); topic.adjustHeat(5); topic.adjustHeat(-100);
        topic.offline();
        assertThrows(BusinessException.class, topic::offline);
        topic.online();
        assertThrows(BusinessException.class, topic::online);

        FeedItem item = FeedItem.of(FeedType.LATEST, 0L, 1L, 2L, 100L, LocalDateTime.now());
        item.updateScore(200); item.markDeleted();

        SocialOutboxEvent e = SocialOutboxEvent.builder().eventId("e1").eventType("PostCreated")
                .routingKey("social.post.created").payloadJson("{}").status(OutboxStatus.PENDING).retryCount(0).build();
        e.markSent(LocalDateTime.now());
        e.markFailed("err", LocalDateTime.now().plusMinutes(1));
        e.resetPending(LocalDateTime.now().plusMinutes(2));
        assertEquals(OutboxStatus.PENDING, e.getStatus());

        for (SocialErrorCode code : SocialErrorCode.values()) assertNotNull(code.getMessage());
        assertEquals(MediaType.IMAGE, MediaType.from(null));
        assertEquals(FeedType.FOLLOWING, FeedType.from(null));
        assertEquals(FollowType.USER, FollowType.from(null));
        assertEquals(TargetType.POST, TargetType.from(null));
        assertEquals(TopicStatus.ONLINE, TopicStatus.from(null));
        assertEquals(CommentStatus.NORMAL, CommentStatus.from(null));
        assertEquals(AuditStatus.PENDING, AuditStatus.from(null));
        assertEquals(OutboxStatus.PENDING, OutboxStatus.from(null));
        PostMedia pm = PostMedia.builder().mediaType(MediaType.VIDEO).mediaUrl("u").auditStatus(AuditStatus.PENDING).deleted(false).build();
        pm.markDeleted();
        PostTag tag = PostTag.builder().topicId(1L).deleted(false).build();
        tag.markDeleted();
        Reply r = Reply.builder().commentId(1L).parentId(2L).rootId(2L).replyToUserId(3L).build();
        assertEquals(1L, r.getCommentId());
    }
}
