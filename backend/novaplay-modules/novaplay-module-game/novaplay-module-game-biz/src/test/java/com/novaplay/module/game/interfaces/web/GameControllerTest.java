package com.novaplay.module.game.interfaces.web;

import com.novaplay.module.game.application.dto.GameBriefDTO;
import com.novaplay.module.game.application.dto.GameDetailDTO;
import com.novaplay.module.game.application.query.GameListQuery;
import com.novaplay.module.game.application.service.GameQueryApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class GameControllerTest {

    @Mock
    private GameQueryApplicationService queryApplicationService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new GameController(queryApplicationService)).build();
    }

    @Test
    @DisplayName("GET /api/v1/games returns list")
    void listGames() throws Exception {
        when(queryApplicationService.listGames(any(GameListQuery.class)))
                .thenReturn(List.of(GameBriefDTO.builder().gameId(1L).gameCode("lol").gameName("英雄联盟").build()));

        mockMvc.perform(get("/api/v1/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].gameCode").value("lol"));
    }

    @Test
    @DisplayName("GET /api/v1/games/{id} returns detail")
    void getGame() throws Exception {
        when(queryApplicationService.getGameDetail(1L))
                .thenReturn(GameDetailDTO.builder().gameId(1L).gameCode("lol").gameName("英雄联盟").build());

        mockMvc.perform(get("/api/v1/games/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.gameId").value(1));
    }
}
