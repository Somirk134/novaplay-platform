package com.novaplay.module.game.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Published rank tier snapshot for a game.
 */
@Data
public class RankDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long rankId;
    private Long gameId;
    private String rankCode;
    private String rankName;
    private int sortOrder;
    private String status;
}
