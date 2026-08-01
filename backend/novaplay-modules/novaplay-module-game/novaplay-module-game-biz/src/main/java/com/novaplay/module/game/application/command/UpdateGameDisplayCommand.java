package com.novaplay.module.game.application.command;

/**
 * Update game display fields.
 */
public record UpdateGameDisplayCommand(String gameName, String description, boolean hot, boolean newGame) {
}
