package com.novaplay.module.game.api;

import com.novaplay.module.game.api.dto.HeroDTO;

import java.util.List;

/**
 * Published API for game heroes.
 */
public interface HeroApi {

    /**
     * List heroes for a game.
     */
    List<HeroDTO> listHeroes(Long gameId);
}
