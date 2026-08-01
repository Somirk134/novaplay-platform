package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.enums.FeedType;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class FeedItem {
    private Long id;
    private FeedType feedType;
    private Long ownerId;
    private Long postId;
    private Long authorId;
    private long score;
    private LocalDateTime publishedAt;
    private String extJson;
    private boolean deleted;

    public static FeedItem of(FeedType feedType, Long ownerId, Long postId, Long authorId, long score, LocalDateTime publishedAt) {
        return FeedItem.builder().feedType(feedType).ownerId(ownerId).postId(postId).authorId(authorId)
                .score(score).publishedAt(publishedAt).deleted(false).build();
    }

    public void markDeleted() { deleted = true; }
    public void updateScore(long score) { this.score = score; }
}
