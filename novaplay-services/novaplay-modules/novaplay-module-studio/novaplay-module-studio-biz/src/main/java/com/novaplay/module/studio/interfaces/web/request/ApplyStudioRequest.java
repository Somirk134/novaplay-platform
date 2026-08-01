package com.novaplay.module.studio.interfaces.web.request;

import lombok.Data;

@Data
public class ApplyStudioRequest {
    private Long userId;
    private String studioName;
    private String applyReason;
}
