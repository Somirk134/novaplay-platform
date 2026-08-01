package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class ImportResultDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Integer successCount;
    private Integer failCount;
    private List<String> failReasons;
}
