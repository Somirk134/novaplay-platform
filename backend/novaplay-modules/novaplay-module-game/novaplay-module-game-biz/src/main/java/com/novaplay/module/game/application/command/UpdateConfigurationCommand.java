package com.novaplay.module.game.application.command;

public record UpdateConfigurationCommand(String configKey, String configValue, String maintenanceStatus) {
}
