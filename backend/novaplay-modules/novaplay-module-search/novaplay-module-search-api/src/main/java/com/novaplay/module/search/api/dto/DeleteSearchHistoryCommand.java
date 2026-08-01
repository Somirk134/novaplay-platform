package com.novaplay.module.search.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class DeleteSearchHistoryCommand implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private Long historyId;
}
