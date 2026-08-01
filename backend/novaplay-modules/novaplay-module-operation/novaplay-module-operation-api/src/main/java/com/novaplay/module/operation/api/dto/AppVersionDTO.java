package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class AppVersionDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long versionId;
    private String platform;
    private String versionName;
    private Integer versionCode;
    private String releaseChannel;
    private String status;
    private Boolean forceUpdate;
    private Integer minSupportVersionCode;
    private String downloadUrl;
    private Integer grayRatio;
    private String releaseNotes;
    private java.time.LocalDateTime publishedAt;
}
