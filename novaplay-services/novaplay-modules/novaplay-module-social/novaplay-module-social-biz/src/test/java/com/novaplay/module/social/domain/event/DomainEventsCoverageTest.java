package com.novaplay.module.social.domain.event;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DomainEventsCoverageTest {
    @Test void allEvents() {
        assertEquals("1", new PostCreatedDomainEvent(1L, 2L).getAggregateId());
        assertEquals("Post", new PostUpdatedDomainEvent(1L).getAggregateType());
        assertEquals("Post", new PostDeletedDomainEvent(1L, 2L).getAggregateType());
        assertEquals("Post", new PostPublishedDomainEvent(1L, 2L).getAggregateType());
        assertEquals("Comment", new CommentCreatedDomainEvent(1L, 2L, 3L).getAggregateType());
        assertEquals("Comment", new CommentDeletedDomainEvent(1L, 2L).getAggregateType());
        assertEquals("Like", new LikeChangedDomainEvent("POST", 1L, 2L, true, 3).getAggregateType());
        assertEquals("Favorite", new FavoriteChangedDomainEvent(1L, 2L, true).getAggregateType());
        assertEquals("Follow", new FollowChangedDomainEvent(1L, "USER", 2L, true, false).getAggregateType());
        assertEquals("Topic", new TopicChangedDomainEvent(1L, "ONLINE", true).getAggregateType());
        assertEquals("Feed", new FeedChangedDomainEvent("LATEST", 0L).getAggregateType());
    }
}
