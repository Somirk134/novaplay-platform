package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class ReviewReplyDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long replyId;
    private Long companionId;
    private Long replierId;
    private String replyType;
    private String replyStatus;
    private String content;
}
