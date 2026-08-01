package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class ReportCommentCommand implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long reporterId;
    private Long commentId;
    private String reportType;
    private java.util.List<Long> evidenceOssFileIds;
}
