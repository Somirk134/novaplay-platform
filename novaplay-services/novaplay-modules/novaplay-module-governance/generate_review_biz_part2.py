#!/usr/bin/env python3
"""Generate domain models, repositories, gateways."""
import os

BASE = os.path.dirname(os.path.abspath(__file__))
BIZ = os.path.join(BASE, "novaplay-module-governance-biz", "src", "main", "java", "com", "novaplay", "module", "governance")
created = []

def w(rel, content):
    path = os.path.join(BIZ, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(content.strip() + "\n")
    created.append(path)

w("domain/model/ReviewDimension.java", '''
package com.novaplay.module.governance.domain.model;

import com.novaplay.module.governance.domain.enums.DimensionCode;
import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;

@Getter
@Builder
public class ReviewDimension {
    private Long id;
    private Long reviewId;
    private DimensionCode dimensionCode;
    private BigDecimal score;
}
''')

w("domain/model/ReviewTag.java", '''
package com.novaplay.module.governance.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReviewTag {
    private Long id;
    private Long reviewId;
    private String tagCode;
}
''')

w("domain/model/ReviewMedia.java", '''
package com.novaplay.module.governance.domain.model;

import com.novaplay.module.governance.domain.enums.MediaType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReviewMedia {
    private Long id;
    private Long reviewId;
    private MediaType mediaType;
    private Long ossFileId;
    private String mediaUrl;
    private String thumbUrl;
    private Integer durationSec;
    private Integer sortOrder;
}
''')

w("domain/model/ReviewAppend.java", '''
package com.novaplay.module.governance.domain.model;

import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class ReviewAppend {
    private Long id;
    private Long reviewId;
    private String content;
    private LocalDateTime appendAt;
}
''')

w("domain/model/ReviewReply.java", '''
package com.novaplay.module.governance.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.domain.enums.ReplyStatus;
import com.novaplay.module.governance.domain.enums.ReplyType;
import com.novaplay.module.governance.domain.enums.ReviewErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ReviewReply {
    private Long id;
    private Long reviewId;
    private Long companionId;
    private Long replierId;
    private ReplyType replyType;
    private ReplyStatus replyStatus;
    private String content;

    public static ReviewReply create(Long reviewId, Long companionId, Long replierId,
                                     ReplyType replyType, String content) {
        return ReviewReply.builder()
                .reviewId(reviewId)
                .companionId(companionId)
                .replierId(replierId)
                .replyType(replyType)
                .replyStatus(ReplyStatus.NORMAL)
                .content(content)
                .build();
    }

    public void softDelete() {
        if (replyStatus == ReplyStatus.DELETED) {
            throw new BusinessException(ReviewErrorCode.INVALID_REVIEW_STATUS);
        }
        replyStatus = ReplyStatus.DELETED;
    }
}
''')

w("domain/model/ReviewLike.java", '''
package com.novaplay.module.governance.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReviewLike {
    private Long id;
    private Long reviewId;
    private Long userId;
    private boolean liked;
}
''')

w("domain/model/ReportEvidence.java", '''
package com.novaplay.module.governance.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReportEvidence {
    private Long id;
    private Long reportId;
    private Long ossFileId;
}
''')

w("domain/model/ReviewReport.java", '''
package com.novaplay.module.governance.domain.model;

import com.novaplay.module.governance.domain.enums.ReportStatus;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.enums.ReportType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ReviewReport {
    @Builder.Default
    private List<ReportEvidence> evidences = new ArrayList<>();
    private Long id;
    private Long reporterId;
    private ReportTargetType targetType;
    private Long targetId;
    private ReportType reportType;
    private ReportStatus status;

    public static ReviewReport create(Long reporterId, Long reviewId, ReportType reportType,
                                      List<Long> ossFileIds) {
        List<ReportEvidence> evidences = new ArrayList<>();
        if (ossFileIds != null) {
            for (Long ossId : ossFileIds) {
                evidences.add(ReportEvidence.builder().ossFileId(ossId).build());
            }
        }
        return ReviewReport.builder()
                .reporterId(reporterId)
                .targetType(ReportTargetType.REVIEW)
                .targetId(reviewId)
                .reportType(reportType)
                .status(ReportStatus.PENDING)
                .evidences(evidences)
                .build();
    }
}
''')

w("domain/model/ReviewStatistics.java", '''
package com.novaplay.module.governance.domain.model;

import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Builder
public class ReviewStatistics {
    private String targetType;
    private Long targetId;
    private BigDecimal avgRating;
    private long reviewCount;
    private BigDecimal goodRate;
    private Map<String, BigDecimal> dimensionAvgs;
    private LocalDateTime lastReviewAt;
}
''')

w("domain/model/Review.java", '''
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
''')

# Repositories
w("domain/repository/ReviewSearchCriteria.java", '''
package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.enums.ReviewStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReviewSearchCriteria {
    private Long companionId;
    private Long studioId;
    private Long userId;
    private ReviewStatus status;
    private String sort;
}
''')

w("domain/repository/ReviewRepository.java", '''
package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.Review;
import java.util.List;
import java.util.Optional;

public interface ReviewRepository {
    Optional<Review> findById(Long id);
    Optional<Review> findByOrderId(Long orderId);
    Review save(Review review);
    void update(Review review);
    List<Review> search(ReviewSearchCriteria criteria, int offset, int limit);
    long count(ReviewSearchCriteria criteria);
    boolean existsByOrderId(Long orderId);
}
''')

w("domain/repository/ReviewDimensionRepository.java", '''
package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.ReviewDimension;
import java.util.List;

public interface ReviewDimensionRepository {
    void saveBatch(Long reviewId, List<ReviewDimension> dimensions);
    List<ReviewDimension> findByReviewId(Long reviewId);
}
''')

w("domain/repository/ReviewTagRepository.java", '''
package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.ReviewTag;
import java.util.List;

public interface ReviewTagRepository {
    void saveBatch(Long reviewId, List<ReviewTag> tags);
    List<ReviewTag> findByReviewId(Long reviewId);
}
''')

w("domain/repository/ReviewMediaRepository.java", '''
package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.ReviewMedia;
import java.util.List;

public interface ReviewMediaRepository {
    void saveBatch(Long reviewId, List<ReviewMedia> media);
    List<ReviewMedia> findByReviewId(Long reviewId);
    void softDeleteByReviewId(Long reviewId);
}
''')

w("domain/repository/ReviewAppendRepository.java", '''
package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.ReviewAppend;
import java.util.Optional;

public interface ReviewAppendRepository {
    ReviewAppend save(ReviewAppend append);
    Optional<ReviewAppend> findByReviewId(Long reviewId);
}
''')

w("domain/repository/ReviewReplyRepository.java", '''
package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.ReviewReply;
import java.util.Optional;

public interface ReviewReplyRepository {
    ReviewReply save(ReviewReply reply);
    Optional<ReviewReply> findByReviewId(Long reviewId);
    void softDelete(Long replyId);
}
''')

w("domain/repository/ReviewLikeRepository.java", '''
package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.ReviewLike;
import java.util.Optional;

public interface ReviewLikeRepository {
    ReviewLike save(ReviewLike like);
    void delete(Long id);
    Optional<ReviewLike> findByReviewIdAndUserId(Long reviewId, Long userId);
    boolean exists(Long reviewId, Long userId);
    long countByReviewId(Long reviewId);
}
''')

w("domain/repository/ReviewReportRepository.java", '''
package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.ReviewReport;
import java.util.Optional;

public interface ReviewReportRepository {
    ReviewReport save(ReviewReport report);
    Optional<ReviewReport> findById(Long reportId);
    Optional<ReviewReport> findByReviewAndReporter(Long reviewId, Long reporterId);
}
''')

# Gateways
w("domain/gateway/OrderGateway.java", '''
package com.novaplay.module.governance.domain.gateway;

import java.time.LocalDateTime;
import java.util.Optional;

public interface OrderGateway {
    Optional<OrderSnapshot> getOrder(Long orderId);
    boolean isReviewable(Long orderId, Long userId);
    LocalDateTime getCompletedAt(Long orderId);

    record OrderSnapshot(Long orderId, Long userId, Long companionId, Long studioId, String status) {}
}
''')

w("domain/gateway/UserGateway.java", '''
package com.novaplay.module.governance.domain.gateway;

public interface UserGateway {
    boolean isActive(Long userId);
}
''')

w("domain/gateway/CompanionGateway.java", '''
package com.novaplay.module.governance.domain.gateway;

public interface CompanionGateway {
    boolean exists(Long companionId);
}
''')

w("domain/gateway/StudioGateway.java", '''
package com.novaplay.module.governance.domain.gateway;

public interface StudioGateway {
    boolean isActive(Long studioId);
}
''')

w("domain/gateway/ReviewCacheGateway.java", '''
package com.novaplay.module.governance.domain.gateway;

import com.novaplay.module.governance.domain.model.ReviewStatistics;
import java.util.Optional;

public interface ReviewCacheGateway {
    void evictDetail(Long reviewId);
    void evictList(Long companionId, Long studioId, Long userId);
    void evictStatistics(String targetType, Long targetId);
    void evictLike(Long reviewId, Long userId);
    void evictReply(Long reviewId);
    void evictReportPending(Long reviewId);
    void putStatistics(ReviewStatistics statistics);
    Optional<ReviewStatistics> getStatistics(String targetType, Long targetId);
}
''')

w("domain/service/ReviewDomainService.java", '''
package com.novaplay.module.governance.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.domain.enums.ReviewErrorCode;
import com.novaplay.module.governance.domain.gateway.CompanionGateway;
import com.novaplay.module.governance.domain.gateway.OrderGateway;
import com.novaplay.module.governance.domain.gateway.StudioGateway;
import com.novaplay.module.governance.domain.gateway.UserGateway;
import com.novaplay.module.governance.domain.model.Review;
import com.novaplay.module.governance.domain.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import java.time.Clock;
import java.time.LocalDateTime;

@RequiredArgsConstructor
public class ReviewDomainService {
    public static final int APPEND_WINDOW_DAYS = 30;

    private final ReviewRepository reviewRepository;
    private final OrderGateway orderGateway;
    private final UserGateway userGateway;
    private final CompanionGateway companionGateway;
    private final StudioGateway studioGateway;
    private final Clock clock;

    public OrderGateway.OrderSnapshot assertCanCreate(Long orderId, Long userId) {
        if (!userGateway.isActive(userId)) {
            throw new BusinessException(ReviewErrorCode.USER_NOT_ACTIVE);
        }
        OrderGateway.OrderSnapshot order = orderGateway.getOrder(orderId)
                .orElseThrow(() -> new BusinessException(ReviewErrorCode.ORDER_NOT_FOUND));
        if (!order.userId().equals(userId)) {
            throw new BusinessException(ReviewErrorCode.PERMISSION_DENIED);
        }
        if (!"PENDING_REVIEW".equals(order.status())) {
            throw new BusinessException(ReviewErrorCode.ORDER_NOT_REVIEWABLE);
        }
        if (reviewRepository.existsByOrderId(orderId)) {
            throw new BusinessException(ReviewErrorCode.DUPLICATE_REVIEW);
        }
        if (!companionGateway.exists(order.companionId())) {
            throw new BusinessException(ReviewErrorCode.COMPANION_NOT_FOUND);
        }
        if (order.studioId() != null && !studioGateway.isActive(order.studioId())) {
            throw new BusinessException(ReviewErrorCode.STUDIO_NOT_ACTIVE);
        }
        return order;
    }

    public void assertCanAppend(Review review, Long userId) {
        if (!review.getUserId().equals(userId)) {
            throw new BusinessException(ReviewErrorCode.PERMISSION_DENIED);
        }
        LocalDateTime completedAt = orderGateway.getCompletedAt(review.getOrderId());
        if (completedAt == null) {
            throw new BusinessException(ReviewErrorCode.APPEND_NOT_ALLOWED);
        }
        LocalDateTime deadline = completedAt.plusDays(APPEND_WINDOW_DAYS);
        if (LocalDateTime.now(clock).isAfter(deadline)) {
            throw new BusinessException(ReviewErrorCode.APPEND_WINDOW_EXPIRED);
        }
    }

    public void assertUserOwns(Review review, Long userId) {
        if (!review.getUserId().equals(userId)) {
            throw new BusinessException(ReviewErrorCode.PERMISSION_DENIED);
        }
    }
}
''')

print("Part2 done:", len(created))
