package com.novaplay.module.user.application.command;

/**
 * Grant growth/experience points (经验值/成长值).
 */
public record GainGrowthCommand(Long userId, int points, String reason) {
}
