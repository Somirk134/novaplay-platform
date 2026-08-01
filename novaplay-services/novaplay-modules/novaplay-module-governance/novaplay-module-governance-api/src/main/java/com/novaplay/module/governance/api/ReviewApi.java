package com.novaplay.module.governance.api;

import com.novaplay.module.governance.api.dto.*;

public interface ReviewApi {
    Long createReview(CreateReviewRequestDTO request);
    Long appendReview(AppendReviewRequestDTO request);
    Long replyReview(ReplyReviewRequestDTO request);
    void likeReview(Long reviewId, Long userId);
    void unlikeReview(Long reviewId, Long userId);
    void approveReview(Long reviewId, Long auditorId);
    void rejectReview(Long reviewId, Long auditorId, String reason);
    void hideReview(Long reviewId, Long operatorId, String reason);
    void restoreReview(Long reviewId, Long operatorId);
    void deleteReview(Long reviewId, Long operatorId, String reason);
}
