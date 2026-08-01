package com.novaplay.module.governance.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.domain.enums.ReviewStatus;
import com.novaplay.module.governance.domain.enums.ReviewErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Review {
    @Builder.Default private List<ReviewDimension> dimensions = new ArrayList<>();
    @Builder.Default private List<ReviewTag> tags = new ArrayList<>();
    @Builder.Default private List<ReviewMedia> media = new ArrayList<>();
  private ReviewAppend append;

    private Long id;
    private Long orderId;
    private Long userId;
    private Long companionId;
    private Long studioId;
    private BigDecimal overallScore;
    private String content;
    private ReviewStatus status;
    private boolean anonymous;
    private LocalDateTime appendTime;
    private int likeCount;
    private int imageCount;
    private boolean defaultReview;
    private Long auditTaskId;
    private String rejectReason;
    private LocalDateTime approvedAt;
    private LocalDateTime hiddenAt;
    private String hiddenReason;
    private String extJson;
    private LocalDateTime createdAt;

    public static Review create(Long orderId, Long userId, Long companionId, Long studioId,
                                BigDecimal overallScore, String content, boolean anonymous,
                                List<ReviewDimension> dimensions, List<ReviewTag> tags,
                                List<ReviewMedia> media, LocalDateTime now) {
        int imageCount = media == null ? 0 : media.size();
        return Review.builder()
                .orderId(orderId)
                .userId(userId)
                .companionId(companionId)
                .studioId(studioId)
                .overallScore(overallScore)
                .content(content)
                .status(ReviewStatus.PENDING)
                .anonymous(anonymous)
                .likeCount(0)
                .imageCount(imageCount)
                .defaultReview(false)
                .dimensions(dimensions == null ? new ArrayList<>() : new ArrayList<>(dimensions))
                .tags(tags == null ? new ArrayList<>() : new ArrayList<>(tags))
                .media(media == null ? new ArrayList<>() : new ArrayList<>(media))
                .createdAt(now)
                .build();
    }

    public void append(String content, LocalDateTime appendAt) {
        assertStatus(ReviewStatus.APPROVED);
        if (append != null || appendTime != null) {
            throw new BusinessException(ReviewErrorCode.APPEND_NOT_ALLOWED);
        }
        append = ReviewAppend.builder().reviewId(id).content(content).appendAt(appendAt).build();
        appendTime = appendAt;
    }

    public void approve(LocalDateTime now) {
        assertStatus(ReviewStatus.PENDING);
        status = ReviewStatus.APPROVED;
        approvedAt = now;
    }

    public void reject(String reason) {
        assertStatus(ReviewStatus.PENDING);
        status = ReviewStatus.REJECTED;
        rejectReason = reason;
    }

    public void hide(Long operatorId, String reason, LocalDateTime now) {
        if (status != ReviewStatus.APPROVED) {
            throw new BusinessException(ReviewErrorCode.INVALID_REVIEW_STATUS);
        }
        status = ReviewStatus.HIDDEN;
        hiddenAt = now;
        hiddenReason = reason;
    }

    public void restore() {
        if (status != ReviewStatus.HIDDEN) {
            throw new BusinessException(ReviewErrorCode.INVALID_REVIEW_STATUS);
        }
        status = ReviewStatus.APPROVED;
        hiddenAt = null;
        hiddenReason = null;
    }

    public void delete() {
        if (status == ReviewStatus.DELETED) {
            throw new BusinessException(ReviewErrorCode.INVALID_REVIEW_STATUS);
        }
        status = ReviewStatus.DELETED;
    }

    public void incrementLike() { likeCount++; }
    public void decrementLike() { if (likeCount > 0) likeCount--; }

    private void assertStatus(ReviewStatus expected) {
        if (status != expected) {
            throw new BusinessException(ReviewErrorCode.INVALID_REVIEW_STATUS);
        }
    }
}
