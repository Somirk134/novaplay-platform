package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class RecommendationSlotDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String slotCode;
    private String slotName;
    private String status;
    private String description;
    private List<RecommendItemDTO> items;
}
