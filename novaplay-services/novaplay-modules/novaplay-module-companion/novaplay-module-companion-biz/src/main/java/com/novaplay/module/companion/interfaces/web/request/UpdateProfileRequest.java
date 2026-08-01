package com.novaplay.module.companion.interfaces.web.request;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String intro;
    private String avatarUrl;
    private String coverUrl;
    private String voiceUrl;
    private Long voiceOssId;
}
