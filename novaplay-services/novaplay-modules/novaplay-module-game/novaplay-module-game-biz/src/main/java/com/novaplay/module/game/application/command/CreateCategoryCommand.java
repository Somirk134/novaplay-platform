package com.novaplay.module.game.application.command;

public record CreateCategoryCommand(String categoryCode, String categoryName, String iconUrl, int sortOrder) {
}
