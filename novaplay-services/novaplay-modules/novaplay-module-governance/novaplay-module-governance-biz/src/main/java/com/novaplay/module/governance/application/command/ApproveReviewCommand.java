package com.novaplay.module.governance.application.command;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ApproveReviewCommand {
    private Long reviewId;
    private Long orderId;
    private Long userId;
    private Long companionId;
    private Long studioId;
    private Long operatorId;
    private Long auditorId;
    private Long replierId;
    private Long reporterId;
    private BigDecimal overallScore;
    private String content;
    private Boolean isAnonymous;
    private String replyType;
    private String reportType;
    private String reason;
    private List<DimensionItem> dimensions;
    private List<String> tags;
    private List<MediaItem> media;
    private List<Long> evidenceOssFileIds;

    @Data public static class DimensionItem { private String dimensionCode; private BigDecimal score; }
    @Data public static class MediaItem {
        private String mediaType; private Long ossFileId; private String mediaUrl;
        private String thumbUrl; private Integer durationSec; private Integer sortOrder;
    }
}
