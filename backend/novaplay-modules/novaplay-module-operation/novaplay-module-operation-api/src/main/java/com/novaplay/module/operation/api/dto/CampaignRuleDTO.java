package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;


@Data
public class CampaignRuleDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String ruleCode;
    private String ruleType;
    private String ruleExprJson;
    private Integer sortOrder;
    private String status;
}
