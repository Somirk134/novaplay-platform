package com.novaplay.module.game.application.command;

public record CreateHeroCommand(String heroCode, String heroName, String iconUrl, int sortOrder) {
}
