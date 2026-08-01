package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;


@Data
public class AppVersionCheckDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Boolean needUpdate;
    private Boolean forceUpdate;
    private String latestVersionName;
    private Integer latestVersionCode;
    private String downloadUrl;
    private String releaseNotes;
}
