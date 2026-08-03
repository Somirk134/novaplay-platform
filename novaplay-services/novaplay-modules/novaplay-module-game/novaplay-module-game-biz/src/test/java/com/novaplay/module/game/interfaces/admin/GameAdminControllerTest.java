package com.novaplay.module.game.interfaces.admin;

import com.novaplay.module.game.application.command.CreateGameCommand;
import com.novaplay.module.game.application.dto.GameDetailDTO;
import com.novaplay.module.game.application.service.GameAdminApplicationService;
import com.novaplay.module.game.application.service.GameAdminQueryApplicationService;
import com.novaplay.module.game.application.service.GameAreaApplicationService;
import com.novaplay.module.game.application.service.GameConfigurationApplicationService;
import com.novaplay.module.game.application.service.GameHeroApplicationService;
import com.novaplay.module.game.application.service.GamePositionApplicationService;
import com.novaplay.module.game.application.service.GameRankApplicationService;
import com.novaplay.module.game.application.service.GameTagApplicationService;
import com.novaplay.module.game.application.service.GameVersionApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class GameAdminControllerTest {

    @Mock private GameAdminApplicationService adminApplicationService;
    @Mock private GameAdminQueryApplicationService adminQueryApplicationService;
    @Mock private GameAreaApplicationService areaApplicationService;
    @Mock private GameRankApplicationService rankApplicationService;
    @Mock private GameHeroApplicationService heroApplicationService;
    @Mock private GamePositionApplicationService positionApplicationService;
    @Mock private GameTagApplicationService tagApplicationService;
    @Mock private GameVersionApplicationService versionApplicationService;
    @Mock private GameConfigurationApplicationService configurationApplicationService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new GameAdminController(
                adminApplicationService, adminQueryApplicationService,
                areaApplicationService, rankApplicationService,
                heroApplicationService, positionApplicationService, tagApplicationService,
                versionApplicationService, configurationApplicationService)).build();
    }

    @Test
    @DisplayName("POST /api/v1/admin/games creates game")
    void createGame() throws Exception {
        when(adminApplicationService.createGame(any(CreateGameCommand.class)))
                .thenReturn(GameDetailDTO.builder().gameId(1L).gameCode("lol").build());

        mockMvc.perform(post("/api/v1/admin/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"gameCode\":\"lol\",\"gameName\":\"英雄联盟\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.gameCode").value("lol"));
    }

    @Test
    @DisplayName("PUT /api/v1/admin/games/{id}/enable enables game")
    void enableGame() throws Exception {
        mockMvc.perform(put("/api/v1/admin/games/1/enable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
        verify(adminApplicationService).enableGame(1L);
    }
}
