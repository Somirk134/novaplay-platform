package com.novaplay.module.companion.interfaces.web.request;

import lombok.Data;

@Data
public class ApplyCompanionRequest {
    private Long userId;
    private String applyReason;
}
