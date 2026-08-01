package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class ImportSensitiveWordsCommand implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String category;
    private List<String> words;
    private String level;
}
