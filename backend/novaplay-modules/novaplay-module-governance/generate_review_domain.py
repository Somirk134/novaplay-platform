#!/usr/bin/env python3
"""Generate Phase 11.2 Review Domain files for novaplay-module-governance."""
import os

BASE = os.path.dirname(os.path.abspath(__file__))
API = os.path.join(BASE, "novaplay-module-governance-api", "src", "main", "java", "com", "novaplay", "module", "governance", "api")
BIZ = os.path.join(BASE, "novaplay-module-governance-biz", "src", "main", "java", "com", "novaplay", "module", "governance")
TEST = os.path.join(BASE, "novaplay-module-governance-biz", "src", "test", "java", "com", "novaplay", "module", "governance")
RES = os.path.join(BASE, "novaplay-module-governance-biz", "src", "main", "resources")

created = []

def w(rel_path, content, root=BIZ):
    path = os.path.join(root, rel_path)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(content.strip() + "\n")
    created.append(path)

# ============ API MODULE ============

w("dto/ReviewDimensionDTO.java", '''
package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class ReviewDimensionDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String dimensionCode;
    private BigDecimal score;
}
''', API)

w("dto/ReviewTagDTO.java", '''
package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class ReviewTagDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String tagCode;
}
''', API)

w("dto/ReviewMediaDTO.java", '''
package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class ReviewMediaDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String mediaType;
    private Long ossFileId;
    private String mediaUrl;
    private String thumbUrl;
    private Integer durationSec;
    private Integer sortOrder;
}
''', API)

w("dto/ReviewAppendDTO.java", '''
package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ReviewAppendDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long appendId;
    private String content;
    private LocalDateTime appendAt;
}
''', API)

w("dto/ReviewReplyDTO.java", '''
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
''', API)

w("dto/ReviewDetailDTO.java", '''
package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReviewDetailDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long reviewId;
    private Long orderId;
    private Long userId;
    private Long companionId;
    private Long studioId;
    private BigDecimal overallScore;
    private String content;
    private String status;
    private Boolean isAnonymous;
    private List<ReviewDimensionDTO> dimensions;
    private List<ReviewTagDTO> tags;
    private List<ReviewMediaDTO> media;
    private ReviewAppendDTO append;
    private ReviewReplyDTO reply;
    private Integer likeCount;
    private Integer imageCount;
    private LocalDateTime createdAt;
    private LocalDateTime appendTime;
}
''', API)

w("dto/ReviewListItemDTO.java", '''
package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReviewListItemDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long reviewId;
    private BigDecimal overallScore;
    private String content;
    private List<ReviewTagDTO> tags;
    private Boolean isAnonymous;
    private Integer likeCount;
    private Boolean hasMedia;
    private Boolean hasReply;
    private LocalDateTime createdAt;
}
''', API)

w("dto/ReviewableDTO.java", '''
package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class ReviewableDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private boolean canReview;
    private boolean canAppend;
    private Long existingReviewId;
    private String reason;
}
''', API)

w("dto/CompanionReviewStatsDTO.java", '''
package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class CompanionReviewStatsDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long companionId;
    private BigDecimal avgRating;
    private Long reviewCount;
    private BigDecimal goodRate;
    private Map<String, BigDecimal> dimensionAvgs;
    private LocalDateTime lastReviewAt;
}
''', API)

w("dto/StudioReviewStatsDTO.java", '''
package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class StudioReviewStatsDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long studioId;
    private BigDecimal avgRating;
    private Long reviewCount;
    private BigDecimal goodRate;
    private LocalDateTime lastReviewAt;
}
''', API)

w("dto/ReportStatusDTO.java", '''
package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class ReportStatusDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long reportId;
    private Long reviewId;
    private String reportType;
    private String status;
}
''', API)

w("dto/CreateReviewRequestDTO.java", '''
package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateReviewRequestDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long orderId;
    private Long userId;
    private BigDecimal overallScore;
    private List<ReviewDimensionDTO> dimensions;
    private List<ReviewTagDTO> tags;
    private List<ReviewMediaDTO> media;
    private String content;
    private Boolean isAnonymous;
}
''', API)

w("dto/AppendReviewRequestDTO.java", '''
package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class AppendReviewRequestDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long reviewId;
    private Long userId;
    private String content;
    private List<ReviewMediaDTO> media;
}
''', API)

w("dto/ReplyReviewRequestDTO.java", '''
package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class ReplyReviewRequestDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long reviewId;
    private Long replierId;
    private String replyType;
    private String content;
}
''', API)

w("dto/ReportReviewRequestDTO.java", '''
package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class ReportReviewRequestDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long reviewId;
    private Long reporterId;
    private String reportType;
    private List<Long> evidenceOssFileIds;
}
''', API)

w("ReviewApi.java", '''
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
''', API)

w("ReviewQueryApi.java", '''
package com.novaplay.module.governance.api;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.governance.api.dto.ReviewDetailDTO;
import com.novaplay.module.governance.api.dto.ReviewListItemDTO;
import com.novaplay.module.governance.api.dto.ReviewableDTO;
import java.util.Optional;

public interface ReviewQueryApi {
    Optional<ReviewDetailDTO> getReviewById(Long reviewId, Long viewerId);
    PageResult<ReviewListItemDTO> listByCompanion(Long companionId, int page, int size, String sort);
    PageResult<ReviewListItemDTO> listByStudio(Long studioId, int page, int size, String sort);
    PageResult<ReviewListItemDTO> listByUser(Long userId, int page, int size);
    Optional<ReviewDetailDTO> getByOrderId(Long orderId);
    ReviewableDTO checkReviewable(Long orderId, Long userId);
}
''', API)

w("ReviewStatisticsApi.java", '''
package com.novaplay.module.governance.api;

import com.novaplay.module.governance.api.dto.CompanionReviewStatsDTO;
import com.novaplay.module.governance.api.dto.StudioReviewStatsDTO;

public interface ReviewStatisticsApi {
    CompanionReviewStatsDTO getCompanionStats(Long companionId);
    StudioReviewStatsDTO getStudioStats(Long studioId);
}
''', API)

w("ReviewReportApi.java", '''
package com.novaplay.module.governance.api;

import com.novaplay.module.governance.api.dto.ReportReviewRequestDTO;
import com.novaplay.module.governance.api.dto.ReportStatusDTO;
import java.util.Optional;

public interface ReviewReportApi {
    Long reportReview(ReportReviewRequestDTO request);
    Optional<ReportStatusDTO> getReportStatus(Long reportId);
}
''', API)

print(f"API files: {len(created)}")
print("Script part 1 done - run full script")
