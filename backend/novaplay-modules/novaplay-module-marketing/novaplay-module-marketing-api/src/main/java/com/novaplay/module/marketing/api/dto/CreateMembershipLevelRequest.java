package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

@Data
public class CreateMembershipLevelRequest implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String levelCode;
    private String levelName;
    private Map<String, Object> privilegesJson;
    private Integer sortOrder;
}
