package com.novaplay.module.governance.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.domain.enums.ReplyStatus;
import com.novaplay.module.governance.domain.enums.ReplyType;
import com.novaplay.module.governance.domain.enums.ReviewErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReviewReplyTest {

    @Test
    @DisplayName("create defaults to NORMAL status")
    void create() {
        ReviewReply reply = ReviewReply.create(1L, 20L, 99L, ReplyType.COMPANION, "感谢评价");
        assertThat(reply.getReplyStatus()).isEqualTo(ReplyStatus.NORMAL);
        assertThat(reply.getReplyType()).isEqualTo(ReplyType.COMPANION);
    }

    @Test
    @DisplayName("softDelete transitions to DELETED")
    void softDelete() {
        ReviewReply reply = ReviewReply.create(1L, 20L, 99L, ReplyType.ADMIN, "回复");
        reply.softDelete();
        assertThat(reply.getReplyStatus()).isEqualTo(ReplyStatus.DELETED);
    }

    @Test
    @DisplayName("double softDelete throws")
    void doubleSoftDelete() {
        ReviewReply reply = ReviewReply.create(1L, 20L, 99L, ReplyType.ADMIN, "回复");
        reply.softDelete();
        BusinessException ex = assertThrows(BusinessException.class, reply::softDelete);
        assertThat(ex.getCode()).isEqualTo(ReviewErrorCode.INVALID_REVIEW_STATUS.getCode());
    }
}
