package com.novaplay.module.game.application.command;

/**
 * Create a new game draft.
 */
public record CreateGameCommand(String gameCode, String gameName) {
}
