package com.novaplay.framework.es.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * Suggest / autocomplete request.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuggestRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String index;
    private String text;
    @Builder.Default
    private int size = 10;
    private List<String> searchTypes;
}
