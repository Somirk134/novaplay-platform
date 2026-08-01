package com.novaplay.module.game.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Published hero snapshot for a game.
 */
@Data
public class HeroDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long heroId;
    private Long gameId;
    private String heroCode;
    private String heroName;
    private String iconUrl;
    private int sortOrder;
    private String status;
}
