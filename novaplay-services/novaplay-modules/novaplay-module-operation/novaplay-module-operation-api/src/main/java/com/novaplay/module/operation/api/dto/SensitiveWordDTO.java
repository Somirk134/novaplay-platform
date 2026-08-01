package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;


@Data
public class SensitiveWordDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long wordId;
    private String word;
    private String category;
    private String level;
    private String status;
}
