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
