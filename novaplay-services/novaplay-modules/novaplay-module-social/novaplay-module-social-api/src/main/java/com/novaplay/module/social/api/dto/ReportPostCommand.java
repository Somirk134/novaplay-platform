package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class ReportPostCommand implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long reporterId;
    private Long postId;
    private String reportType;
    private java.util.List<Long> evidenceOssFileIds;
}
