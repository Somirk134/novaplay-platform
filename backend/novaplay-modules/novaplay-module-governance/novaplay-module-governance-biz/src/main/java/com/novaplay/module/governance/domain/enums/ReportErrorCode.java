package com.novaplay.module.governance.domain.enums;

import com.novaplay.common.enums.ErrorCode;

/**
 * Freeze §23.4.3 Report error codes.
 */
public enum ReportErrorCode implements ErrorCode {
    GOV_REPORT_TARGET_TYPE_INVALID(100930, "举报目标类型非法或未启用"),
    GOV_REPORT_TYPE_INVALID(100931, "举报类型非法"),
    GOV_REPORT_DUPLICATE(100932, "已存在进行中的举报"),
    GOV_REPORT_NOT_FOUND(100933, "举报记录不存在"),
    GOV_REPORT_CANCEL_FORBIDDEN(100934, "当前状态或非本人不可取消举报"),
    GOV_REPORT_STATUS_INVALID(100935, "非法举报状态转移");

    private final int code;
    private final String message;

    ReportErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
