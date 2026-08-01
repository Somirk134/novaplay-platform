package com.novaplay.module.game.application.command;

public record CreatePositionCommand(String positionCode, String positionName, int sortOrder) {
}
