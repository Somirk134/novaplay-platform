#!/usr/bin/env python3
"""Generate persistence layer."""
import os

BASE = os.path.dirname(os.path.abspath(__file__))
BIZ = os.path.join(BASE, "novaplay-module-governance-biz", "src", "main", "java", "com", "novaplay", "module", "governance")

def w(rel, content):
    path = os.path.join(BIZ, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(content.strip() + "\n")

tables = [
    ("GovReviewDO", "gov_review", [
        "orderId", "userId", "companionId", "studioId", "overallScore", "content", "status",
        "isAnonymous", "appendTime", "likeCount", "imageCount", "isDefault", "auditTaskId",
        "rejectReason", "approvedAt", "hiddenAt", "hiddenReason", "extJson"
    ], [
        "Long orderId", "Long userId", "Long companionId", "Long studioId",
        "java.math.BigDecimal overallScore", "String content", "String status",
        "Boolean isAnonymous", "java.time.LocalDateTime appendTime", "Integer likeCount",
        "Integer imageCount", "Boolean isDefault", "Long auditTaskId",
        "String rejectReason", "java.time.LocalDateTime approvedAt",
        "java.time.LocalDateTime hiddenAt", "String hiddenReason", "String extJson"
    ]),
    ("GovReviewDimensionDO", "gov_review_dimension", ["reviewId", "dimensionCode", "score"],
     ["Long reviewId", "String dimensionCode", "java.math.BigDecimal score"]),
    ("GovReviewTagDO", "gov_review_tag", ["reviewId", "tagCode"], ["Long reviewId", "String tagCode"]),
    ("GovReviewMediaDO", "gov_review_media",
     ["reviewId", "mediaType", "ossFileId", "mediaUrl", "thumbUrl", "durationSec", "sortOrder"],
     ["Long reviewId", "String mediaType", "Long ossFileId", "String mediaUrl",
      "String thumbUrl", "Integer durationSec", "Integer sortOrder"]),
    ("GovReviewAppendDO", "gov_review_append", ["reviewId", "content", "appendAt"],
     ["Long reviewId", "String content", "java.time.LocalDateTime appendAt"]),
    ("GovReviewReplyDO", "gov_review_reply",
     ["reviewId", "companionId", "replierId", "replyType", "replyStatus", "content"],
     ["Long reviewId", "Long companionId", "Long replierId", "String replyType",
      "String replyStatus", "String content"]),
    ("GovReviewLikeDO", "gov_review_like", ["reviewId", "userId", "liked"],
     ["Long reviewId", "Long userId", "Boolean liked"]),
    ("GovReportDO", "gov_report", ["reporterId", "targetType", "targetId", "reportType", "status"],
     ["Long reporterId", "String targetType", "Long targetId", "String reportType", "String status"]),
    ("GovReportEvidenceDO", "gov_report_evidence", ["reportId", "ossFileId"],
     ["Long reportId", "Long ossFileId"]),
]

for cls, table, _, field_defs in tables:
    fields = "\n".join(f"    private {fd};" for fd in field_defs)
    w(f"infrastructure/persistence/dataobject/{cls}.java", f'''
package com.novaplay.module.governance.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("{table}")
public class {cls} extends BaseEntity {{
{fields}
}}
''')

for cls, table, _, _ in tables:
    mapper_name = cls.replace("DO", "Mapper")
    w(f"infrastructure/persistence/mapper/{mapper_name}.java", f'''
package com.novaplay.module.governance.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.{cls};
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface {mapper_name} extends BaseMapper<{cls}> {{
}}
''')

print("Persistence DOs and mappers done")
