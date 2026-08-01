package com.novaplay.module.game.application.command;

public record CreateRankCommand(String rankCode, String rankName, int sortOrder) {
}
