package com.novaplay.module.governance.config;

import com.novaplay.module.governance.api.dto.ReportDetailDTO;
import com.novaplay.module.governance.domain.gateway.ReportCacheGateway;
import com.novaplay.module.governance.domain.model.*;
import com.novaplay.module.governance.domain.repository.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.List;
import java.util.Optional;

@Configuration
@Profile("standalone")
public class StandaloneGovernancePersistenceConfiguration {

    @Bean
    public ReviewRepository reviewRepository() {
        return new ReviewRepository() {
            @Override public Optional<Review> findById(Long id) { return Optional.empty(); }
            @Override public Optional<Review> findByOrderId(Long orderId) { return Optional.empty(); }
            @Override public Review save(Review review) { return review; }
            @Override public void update(Review review) { }
            @Override public List<Review> search(ReviewSearchCriteria criteria, int offset, int limit) { return List.of(); }
            @Override public long count(ReviewSearchCriteria criteria) { return 0L; }
            @Override public boolean existsByOrderId(Long orderId) { return false; }
        };
    }

    @Bean
    public ReviewDimensionRepository reviewDimensionRepository() {
        return new ReviewDimensionRepository() {
            @Override public void saveBatch(Long reviewId, List<ReviewDimension> dimensions) { }
            @Override public List<ReviewDimension> findByReviewId(Long reviewId) { return List.of(); }
        };
    }

    @Bean
    public ReviewTagRepository reviewTagRepository() {
        return new ReviewTagRepository() {
            @Override public void saveBatch(Long reviewId, List<ReviewTag> tags) { }
            @Override public List<ReviewTag> findByReviewId(Long reviewId) { return List.of(); }
        };
    }

    @Bean
    public ReviewMediaRepository reviewMediaRepository() {
        return new ReviewMediaRepository() {
            @Override public void saveBatch(Long reviewId, List<ReviewMedia> media) { }
            @Override public List<ReviewMedia> findByReviewId(Long reviewId) { return List.of(); }
            @Override public void softDeleteByReviewId(Long reviewId) { }
        };
    }

    @Bean
    public ReviewAppendRepository reviewAppendRepository() {
        return new ReviewAppendRepository() {
            @Override public ReviewAppend save(ReviewAppend append) { return append; }
            @Override public Optional<ReviewAppend> findByReviewId(Long reviewId) { return Optional.empty(); }
        };
    }

    @Bean
    public ReviewReplyRepository reviewReplyRepository() {
        return new ReviewReplyRepository() {
            @Override public ReviewReply save(ReviewReply reply) { return reply; }
            @Override public Optional<ReviewReply> findByReviewId(Long reviewId) { return Optional.empty(); }
            @Override public void softDelete(Long replyId) { }
        };
    }

    @Bean
    public ReviewLikeRepository reviewLikeRepository() {
        return new ReviewLikeRepository() {
            @Override public ReviewLike save(ReviewLike like) { return like; }
            @Override public void delete(Long id) { }
            @Override public Optional<ReviewLike> findByReviewIdAndUserId(Long reviewId, Long userId) { return Optional.empty(); }
            @Override public boolean exists(Long reviewId, Long userId) { return false; }
            @Override public long countByReviewId(Long reviewId) { return 0L; }
        };
    }

    @Bean
    public ReportRepository reportRepository() {
        return new ReportRepository() {
            @Override public Report save(Report report, List<GovOutboxEvent> outboxEvents) { return report; }
            @Override public void saveOutboxEvents(List<GovOutboxEvent> outboxEvents) { }
            @Override public Report update(Report report, List<GovOutboxEvent> outboxEvents) { return report; }
            @Override public Optional<Report> findById(Long reportId) { return Optional.empty(); }
            @Override public Optional<Report> findByReporterAndTarget(Long reporterId, String targetType, Long targetId) { return Optional.empty(); }
            @Override public Optional<Report> findActiveByReporterAndTarget(Long reporterId, String targetType, Long targetId) { return Optional.empty(); }
            @Override public void softDelete(Long reportId) { }
            @Override public ReportTargetStatistics countByTarget(String targetType, Long targetId) {
                return new ReportTargetStatistics(0, 0, 0, 0, null);
            }
        };
    }

    @Bean
    public OutboxRepository governanceOutboxRepository() {
        return new OutboxRepository() {
            @Override public GovOutboxEvent save(GovOutboxEvent event) { return event; }
            @Override public void update(GovOutboxEvent event) { }
            @Override public List<GovOutboxEvent> findPending(java.time.LocalDateTime before, int limit) { return List.of(); }
        };
    }

    @Bean
    public ReportCacheGateway reportCacheGateway() {
        return new ReportCacheGateway() {
            @Override public void evictDetail(Long reportId) { }
            @Override public void evictPending(String targetType, Long targetId) { }
            @Override public void evictReviewPending(Long reviewId) { }
            @Override public void putDetail(ReportDetailDTO detail) { }
            @Override public Optional<ReportDetailDTO> getDetail(Long reportId) { return Optional.empty(); }
        };
    }

    @Bean
    public ReviewReportRepository reviewReportRepository() {
        return new ReviewReportRepository() {
            @Override public ReviewReport save(ReviewReport report) { return report; }
            @Override public Optional<ReviewReport> findById(Long reportId) { return Optional.empty(); }
            @Override public Optional<ReviewReport> findByReviewAndReporter(Long reviewId, Long reporterId) { return Optional.empty(); }
        };
    }
}
