package com.novaplay.module.governance.domain.model;

import lombok.Builder;
import lombok.Getter;

/**
 * Evidence entity belonging to Report aggregate.
 */
@Getter
@Builder
public class Evidence {
    private Long id;
    private Long reportId;
    private Long ossFileId;
    private int sortOrder;
}
