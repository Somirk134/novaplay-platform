package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class PublishHomeConfigurationCommand implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String channel;
    private String configName;
    private String tabConfigJson;
    private String feedConfigJson;
    private String decorationJson;
    private List<HomeModuleDTO> modules;
}
