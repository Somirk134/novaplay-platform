package com.novaplay.module.operation.domain.enums;

import com.novaplay.common.enums.ErrorCode;

public enum OperationErrorCode implements ErrorCode {
    BANNER_NOT_FOUND(101301, "Banner???"),
    INVALID_BANNER_STATUS(101302, "Banner????????"),
    ANNOUNCEMENT_NOT_FOUND(101303, "?????"),
    INVALID_ANNOUNCEMENT_STATUS(101304, "??????????"),
    PIN_LIMIT_EXCEEDED(101305, "????????"),
    CAMPAIGN_NOT_FOUND(101306, "?????"),
    DUPLICATE_CAMPAIGN_CODE(101307, "???????"),
    INVALID_CAMPAIGN_STATUS(101308, "??????????"),
    CAMPAIGN_TIME_INVALID(101309, "???????"),
    RECOMMEND_SLOT_NOT_FOUND(101310, "??????"),
    DUPLICATE_RECOMMEND_ITEM(101311, "???????"),
    HOME_CONFIG_NOT_FOUND(101312, "???????"),
    STARTUP_PAGE_NOT_FOUND(101313, "??????"),
    APP_VERSION_NOT_FOUND(101314, "App?????"),
    DUPLICATE_APP_VERSION(101315, "App?????"),
    SENSITIVE_WORD_NOT_FOUND(101316, "??????"),
    DUPLICATE_SENSITIVE_WORD(101317, "??????"),
    PERMISSION_DENIED(101318, "????"),
    INVALID_LINK_TARGET(101319, "???????"),
    PRIZE_NOT_FOUND(101320, "?????"),
    PRIZE_STOCK_INSUFFICIENT(101321, "??????");

    private final int code;
    private final String message;

    OperationErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override public int getCode() { return code; }
    @Override public String getMessage() { return message; }
}
