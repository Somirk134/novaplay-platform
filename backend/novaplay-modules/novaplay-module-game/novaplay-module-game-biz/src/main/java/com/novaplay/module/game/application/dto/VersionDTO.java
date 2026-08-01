package com.novaplay.module.game.application.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VersionDTO {

    private Long versionId;
    private Long gameId;
    private String versionCode;
    private String versionName;
    private String status;
    private LocalDateTime publishedAt;
}
