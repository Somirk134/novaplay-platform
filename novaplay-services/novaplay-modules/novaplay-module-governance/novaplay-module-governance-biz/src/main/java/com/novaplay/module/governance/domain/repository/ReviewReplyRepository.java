package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.ReviewReply;
import java.util.Optional;

public interface ReviewReplyRepository {
    ReviewReply save(ReviewReply reply);
    Optional<ReviewReply> findByReviewId(Long reviewId);
    void softDelete(Long replyId);
}
