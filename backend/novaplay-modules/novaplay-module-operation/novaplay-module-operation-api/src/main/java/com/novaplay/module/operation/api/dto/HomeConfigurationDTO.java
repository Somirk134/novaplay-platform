package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class HomeConfigurationDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long configId;
    private String channel;
    private String configName;
    private String status;
    private String tabConfigJson;
    private String feedConfigJson;
    private String decorationJson;
    private java.time.LocalDateTime publishedAt;
    private List<HomeModuleDTO> modules;
}
