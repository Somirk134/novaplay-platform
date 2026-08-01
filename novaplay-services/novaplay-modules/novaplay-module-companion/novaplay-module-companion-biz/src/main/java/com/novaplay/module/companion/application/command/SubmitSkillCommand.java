package com.novaplay.module.companion.application.command;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SubmitSkillCommand {
    private Long companionId;
    private Long companionGameId;
    private BigDecimal winRate;
    private Integer totalGames;
    private Integer mvpCount;
    private String specialtyDesc;
}
