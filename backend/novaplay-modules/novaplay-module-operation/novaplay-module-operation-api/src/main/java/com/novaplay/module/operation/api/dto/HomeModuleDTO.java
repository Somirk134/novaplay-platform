package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;


@Data
public class HomeModuleDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String moduleCode;
    private String moduleType;
    private String title;
    private Integer sortOrder;
    private Boolean visible;
    private String moduleJson;
}
