package com.novaplay.module.social.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.AuditStatus;
import com.novaplay.module.social.domain.enums.PostStatus;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.enums.Visibility;
import com.novaplay.module.social.domain.model.vo.ContentBody;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Post {
    private Long id;
    private Long authorId;
    private ContentBody content;
    private PostStatus status;
    private Visibility visibility;
    private AuditStatus auditStatus;
    private Long auditTaskId;
    private LocalDateTime publishedAt;
    private PostRelation relation;
    private String coverUrl;
    private long likeCount;
    private long commentCount;
    private long favoriteCount;
    private long shareCount;
    private long viewCount;
    private boolean draft;
    private String ipRegion;
    private String extJson;
    private boolean deleted;
    @Builder.Default private List<PostMedia> media = new ArrayList<>();
    @Builder.Default private List<PostTag> tags = new ArrayList<>();

    public static Post createDraft(Long authorId, ContentBody content, Visibility visibility, PostRelation relation) {
        return Post.builder()
                .authorId(authorId)
                .content(content)
                .status(PostStatus.DRAFT)
                .visibility(visibility == null ? Visibility.PUBLIC : visibility)
                .auditStatus(AuditStatus.PENDING)
                .relation(relation == null ? PostRelation.of(null, null, null) : relation)
                .likeCount(0).commentCount(0).favoriteCount(0).shareCount(0).viewCount(0)
                .draft(true).deleted(false)
                .media(new ArrayList<>()).tags(new ArrayList<>())
                .build();
    }

    public void update(ContentBody content, Visibility visibility, PostRelation relation, String coverUrl) {
        assertMutable();
        if (content != null) this.content = content;
        if (visibility != null) this.visibility = visibility;
        if (relation != null) this.relation = relation;
        if (coverUrl != null) this.coverUrl = coverUrl;
    }

    public void attachMedia(List<PostMedia> items) {
        assertMutable();
        this.media = items == null ? new ArrayList<>() : new ArrayList<>(items);
    }

    public void bindTopics(List<Long> topicIds) {
        assertMutable();
        List<PostTag> next = new ArrayList<>();
        if (topicIds != null) {
            for (Long topicId : topicIds) {
                next.add(PostTag.builder().postId(id).topicId(topicId).deleted(false).build());
            }
        }
        this.tags = next;
    }

    public void submitAudit() {
        if (status != PostStatus.DRAFT && status != PostStatus.REJECTED) {
            throw new BusinessException(SocialErrorCode.INVALID_POST_STATUS);
        }
        status = PostStatus.PENDING_AUDIT;
        auditStatus = AuditStatus.PENDING;
        draft = false;
    }

    public void publish(LocalDateTime now) {
        if (status != PostStatus.PENDING_AUDIT && status != PostStatus.HIDDEN && status != PostStatus.DRAFT) {
            throw new BusinessException(SocialErrorCode.INVALID_POST_STATUS);
        }
        status = PostStatus.PUBLISHED;
        auditStatus = AuditStatus.APPROVED;
        publishedAt = now;
        draft = false;
    }

    public void hide() {
        if (status == PostStatus.DELETED) {
            throw new BusinessException(SocialErrorCode.INVALID_POST_STATUS);
        }
        status = PostStatus.HIDDEN;
    }

    public void delete() {
        status = PostStatus.DELETED;
        deleted = true;
    }

    public void increaseLike() { likeCount++; }
    public void decreaseLike() { if (likeCount > 0) likeCount--; }
    public void increaseComment() { commentCount++; }
    public void decreaseComment() { if (commentCount > 0) commentCount--; }
    public void increaseFavorite() { favoriteCount++; }
    public void decreaseFavorite() { if (favoriteCount > 0) favoriteCount--; }

    public boolean isPublishedPublic() {
        return status == PostStatus.PUBLISHED && visibility == Visibility.PUBLIC && !deleted;
    }

    private void assertMutable() {
        if (status == PostStatus.DELETED || deleted) {
            throw new BusinessException(SocialErrorCode.INVALID_POST_STATUS);
        }
    }
}
