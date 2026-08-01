#!/usr/bin/env python3
"""Generate biz layer Review Domain files."""
import os

BASE = os.path.dirname(os.path.abspath(__file__))
BIZ = os.path.join(BASE, "novaplay-module-governance-biz", "src", "main", "java", "com", "novaplay", "module", "governance")
TEST = os.path.join(BASE, "novaplay-module-governance-biz", "src", "test", "java", "com", "novaplay", "module", "governance")
created = []

def w(rel, content):
    path = os.path.join(BIZ, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(content.strip() + "\n")
    created.append(path)

def t(rel, content):
    path = os.path.join(TEST, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(content.strip() + "\n")
    created.append(path)

# ===== ENUMS =====
w("domain/enums/ReviewStatus.java", '''
package com.novaplay.module.governance.domain.enums;

public enum ReviewStatus {
    PENDING, APPROVED, REJECTED, HIDDEN, DELETED
}
''')

w("domain/enums/ReplyStatus.java", '''
package com.novaplay.module.governance.domain.enums;

public enum ReplyStatus {
    NORMAL, DELETED
}
''')

w("domain/enums/ReplyType.java", '''
package com.novaplay.module.governance.domain.enums;

public enum ReplyType {
    COMPANION, STUDIO, ADMIN
}
''')

w("domain/enums/MediaType.java", '''
package com.novaplay.module.governance.domain.enums;

public enum MediaType {
    IMAGE, VIDEO, VOICE
}
''')

w("domain/enums/DimensionCode.java", '''
package com.novaplay.module.governance.domain.enums;

public enum DimensionCode {
    SERVICE, SKILL, ATTITUDE, COMMUNICATION, PUNCTUALITY
}
''')

w("domain/enums/ReportType.java", '''
package com.novaplay.module.governance.domain.enums;

public enum ReportType {
    HARASSMENT, FRAUD, VIOLATION, OTHER
}
''')

w("domain/enums/ReportStatus.java", '''
package com.novaplay.module.governance.domain.enums;

public enum ReportStatus {
    PENDING, PROCESSING, RESOLVED, REJECTED
}
''')

w("domain/enums/ReportTargetType.java", '''
package com.novaplay.module.governance.domain.enums;

public enum ReportTargetType {
    REVIEW
}
''')

w("domain/enums/ReviewErrorCode.java", '''
package com.novaplay.module.governance.domain.enums;

import com.novaplay.common.enums.ErrorCode;

public enum ReviewErrorCode implements ErrorCode {
    REVIEW_NOT_FOUND(100901, "评价不存在"),
    ORDER_NOT_FOUND(100902, "订单不存在"),
    ORDER_NOT_REVIEWABLE(100903, "订单状态不可评价"),
    DUPLICATE_REVIEW(100904, "该订单已评价"),
    INVALID_REVIEW_STATUS(100905, "评价状态不允许该操作"),
    INVALID_STATUS_TRANSITION(100906, "非法状态流转"),
    PERMISSION_DENIED(100907, "无权操作该评价"),
    USER_NOT_ACTIVE(100908, "用户状态异常"),
    COMPANION_NOT_FOUND(100909, "陪玩师不存在"),
    STUDIO_NOT_ACTIVE(100910, "工作室不可用"),
    APPEND_NOT_ALLOWED(100911, "不可追评"),
    APPEND_WINDOW_EXPIRED(100912, "追评窗口已过期"),
    DUPLICATE_REPLY(100913, "该评价已有回复"),
    DUPLICATE_LIKE(100914, "已点赞"),
    LIKE_NOT_FOUND(100915, "未点赞"),
    DUPLICATE_REPORT(100916, "已举报该评价"),
    REPORT_NOT_FOUND(100917, "举报记录不存在");

    private final int code;
    private final String message;

    ReviewErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override public int getCode() { return code; }
    @Override public String getMessage() { return message; }
}
''')

# ===== DOMAIN EVENTS =====
EVENT_TEMPLATE = '''
package com.novaplay.module.governance.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class {class_name} extends AbstractDomainEvent {{
{fields}
    public {class_name}({ctor_params}) {{
{assignments}
    }}

    @Override public String getAggregateId() {{ return String.valueOf({agg_id}); }}
    @Override public String getAggregateType() {{ return "Review"; }}
}}
'''

events = [
    ("ReviewCreatedEvent", "Long reviewId, Long orderId, Long userId, Long companionId, String status", "reviewId"),
    ("ReviewUpdatedEvent", "Long reviewId, String changeType", "reviewId"),
    ("ReviewDeletedEvent", "Long reviewId, String deleteReason, Long operatorId", "reviewId"),
    ("ReviewLikedEvent", "Long reviewId, Long userId, boolean liked, int likeCount", "reviewId"),
    ("ReviewReportedEvent", "Long reviewId, Long reportId, Long reporterId, String reportType", "reviewId"),
    ("ReviewApprovedEvent", "Long reviewId, Long companionId, java.math.BigDecimal overallScore", "reviewId"),
    ("ReviewRejectedEvent", "Long reviewId, String reason", "reviewId"),
    ("ReviewRepliedEvent", "Long reviewId, Long replyId, String replyType, Long replierId", "reviewId"),
    ("ReviewStatisticsChangedEvent", "String targetType, Long targetId, java.math.BigDecimal avgRating, long reviewCount", "targetId"),
]

for cls, params, agg in events:
    fields = []
    assignments = []
    for p in params.split(", "):
        name = p.split(" ")[-1]
        fields.append(f"    private final {p};")
        assignments.append(f"        this.{name} = {name};")
    w(f"domain/event/{cls}.java", EVENT_TEMPLATE.format(
        class_name=cls,
        fields="\n".join(fields),
        ctor_params=params,
        assignments="\n".join(assignments),
        agg_id=agg.split(" ")[-1] if " " in agg else agg
    ))

print("Enums and events done:", len(created))
