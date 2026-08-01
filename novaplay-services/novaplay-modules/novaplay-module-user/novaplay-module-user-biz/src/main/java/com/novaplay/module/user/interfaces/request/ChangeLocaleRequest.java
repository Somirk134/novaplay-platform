package com.novaplay.module.user.interfaces.request;

import lombok.Data;

/**
 * Change interface language and/or timezone; {@code null} keeps the
 * current value.
 */
@Data
public class ChangeLocaleRequest {

    /** BCP-47 style language tag, e.g. zh-CN. */
    private String language;

    /** IANA timezone id, e.g. Asia/Shanghai. */
    private String timezone;
}
