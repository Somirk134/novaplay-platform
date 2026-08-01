package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;


@Data
public class CreateAppVersionCommand implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String platform;
    private String versionName;
    private Integer versionCode;
    private String releaseChannel;
    private Boolean forceUpdate;
    private Integer minSupportVersionCode;
    private String downloadUrl;
    private Integer grayRatio;
    private String releaseNotes;
}
