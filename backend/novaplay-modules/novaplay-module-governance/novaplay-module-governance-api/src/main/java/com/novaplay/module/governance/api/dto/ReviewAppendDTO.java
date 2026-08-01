package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ReviewAppendDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long appendId;
    private String content;
    private LocalDateTime appendAt;
}
