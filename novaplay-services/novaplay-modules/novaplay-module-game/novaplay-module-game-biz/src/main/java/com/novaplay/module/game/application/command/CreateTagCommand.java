package com.novaplay.module.game.application.command;

public record CreateTagCommand(String tagCode, String tagName, int sortOrder) {
}
