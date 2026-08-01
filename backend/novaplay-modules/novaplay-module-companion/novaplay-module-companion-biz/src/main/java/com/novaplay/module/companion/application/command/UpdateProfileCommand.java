package com.novaplay.module.companion.application.command;

import lombok.Data;

@Data
public class UpdateProfileCommand {
    private Long companionId;
    private String intro;
    private String avatarUrl;
    private String coverUrl;
    private String voiceUrl;
    private Long voiceOssId;
}
