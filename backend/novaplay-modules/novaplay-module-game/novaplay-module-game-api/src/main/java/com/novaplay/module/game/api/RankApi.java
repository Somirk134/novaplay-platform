package com.novaplay.module.game.api;

import com.novaplay.module.game.api.dto.RankDTO;

import java.util.List;

/**
 * Published API for game rank tiers.
 */
public interface RankApi {

    /**
     * List rank tiers for a game.
     */
    List<RankDTO> listRanks(Long gameId);
}
