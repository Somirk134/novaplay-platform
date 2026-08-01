package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;


@Data
public class CheckAppVersionQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String platform;
    private String currentVersion;
    private Integer currentVersionCode;
}
