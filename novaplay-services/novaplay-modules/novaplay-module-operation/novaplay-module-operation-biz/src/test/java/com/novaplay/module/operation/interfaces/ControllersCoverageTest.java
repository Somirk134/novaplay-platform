package com.novaplay.module.operation.interfaces;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.operation.api.OperationApi;
import com.novaplay.module.operation.api.OperationQueryApi;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.interfaces.admin.OperationAdminController;
import com.novaplay.module.operation.interfaces.web.OperationController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ControllersCoverageTest {
    @Mock private OperationApi operationApi;
    @Mock private OperationQueryApi operationQueryApi;
    private MockMvc webMvc;
    private MockMvc adminMvc;

    @BeforeEach
    void setUp() {
        webMvc = MockMvcBuilders.standaloneSetup(new OperationController(operationApi, operationQueryApi)).build();
        adminMvc = MockMvcBuilders.standaloneSetup(new OperationAdminController(operationApi, operationQueryApi)).build();
    }

    @Test void webEndpoints() throws Exception {
        when(operationQueryApi.listActiveBanners(any())).thenReturn(List.of(new BannerDTO()));
        webMvc.perform(get("/api/v1/banner").param("slot", "HOME")).andExpect(status().isOk());

        when(operationQueryApi.listAnnouncements(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        webMvc.perform(get("/api/v1/announcement")).andExpect(status().isOk());

        when(operationQueryApi.getAnnouncement(any())).thenReturn(new AnnouncementDTO());
        webMvc.perform(get("/api/v1/announcement/1")).andExpect(status().isOk());

        doNothing().when(operationApi).recordAnnouncementRead(any());
        webMvc.perform(post("/api/v1/announcement/1/read").param("userId", "9")).andExpect(status().isOk());

        when(operationQueryApi.listOnlineCampaigns(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        webMvc.perform(get("/api/v1/campaign")).andExpect(status().isOk());

        when(operationQueryApi.getCampaign(any())).thenReturn(new CampaignDTO());
        webMvc.perform(get("/api/v1/campaign/C1")).andExpect(status().isOk());

        when(operationQueryApi.getRecommendSlot(any())).thenReturn(new RecommendationSlotDTO());
        webMvc.perform(get("/api/v1/recommendation/HOME")).andExpect(status().isOk());

        when(operationQueryApi.getHomeConfiguration(any())).thenReturn(new HomeConfigurationDTO());
        webMvc.perform(get("/api/v1/home")).andExpect(status().isOk());

        when(operationQueryApi.getStartupPage(any())).thenReturn(new StartupPageDTO());
        webMvc.perform(get("/api/v1/startup").param("platform", "ANDROID")).andExpect(status().isOk());

        when(operationQueryApi.checkAppVersion(any())).thenReturn(new AppVersionCheckDTO());
        webMvc.perform(get("/api/v1/version/check").param("platform", "ANDROID")).andExpect(status().isOk());
    }

    @Test void adminEndpoints() throws Exception {
        when(operationApi.createBanner(any())).thenReturn(1L);
        adminMvc.perform(post("/api/v1/admin/banner")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"slotCode\":\"HOME\",\"title\":\"t\",\"imageUrl\":\"img\",\"timeWindow\":{\"startAt\":\"2026-01-01T00:00:00\",\"endAt\":\"2026-12-31T23:59:59\"}}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data").value(1));

        doNothing().when(operationApi).updateBanner(any());
        adminMvc.perform(put("/api/v1/admin/banner/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"t2\",\"imageUrl\":\"img2\"}"))
                .andExpect(status().isOk());

        doNothing().when(operationApi).publishBanner(any());
        adminMvc.perform(post("/api/v1/admin/banner/1/publish")).andExpect(status().isOk());

        doNothing().when(operationApi).unpublishBanner(any());
        adminMvc.perform(post("/api/v1/admin/banner/1/unpublish")).andExpect(status().isOk());

        doNothing().when(operationApi).reorderBanners(any());
        adminMvc.perform(put("/api/v1/admin/banner/reorder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"slotCode\":\"HOME\",\"orderedIds\":[2,1]}"))
                .andExpect(status().isOk());

        when(operationApi.publishAnnouncement(any())).thenReturn(2L);
        adminMvc.perform(post("/api/v1/admin/announcement")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"t\",\"content\":\"c\",\"category\":\"SYSTEM\"}"))
                .andExpect(status().isOk());

        doNothing().when(operationApi).withdrawAnnouncement(any());
        adminMvc.perform(post("/api/v1/admin/announcement/2/withdraw")).andExpect(status().isOk());

        doNothing().when(operationApi).pinAnnouncement(any());
        adminMvc.perform(post("/api/v1/admin/announcement/2/pin").param("pinned", "true")).andExpect(status().isOk());

        when(operationApi.createCampaign(any())).thenReturn(3L);
        adminMvc.perform(post("/api/v1/admin/campaign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"campaignCode\":\"C1\",\"title\":\"t\",\"timeWindow\":{\"startAt\":\"2026-01-01T00:00:00\",\"endAt\":\"2026-12-31T23:59:59\"}}"))
                .andExpect(status().isOk());

        doNothing().when(operationApi).onlineCampaign(any());
        adminMvc.perform(post("/api/v1/admin/campaign/3/online")).andExpect(status().isOk());

        doNothing().when(operationApi).offlineCampaign(any());
        adminMvc.perform(post("/api/v1/admin/campaign/3/offline")).andExpect(status().isOk());

        when(operationQueryApi.getRecommendSlot(any())).thenReturn(new RecommendationSlotDTO());
        adminMvc.perform(get("/api/v1/admin/recommendation/HOME")).andExpect(status().isOk());

        doNothing().when(operationApi).upsertRecommendItems(any());
        adminMvc.perform(put("/api/v1/admin/recommendation/HOME")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[]}"))
                .andExpect(status().isOk());

        when(operationQueryApi.getHomeConfiguration(any())).thenReturn(new HomeConfigurationDTO());
        adminMvc.perform(get("/api/v1/admin/home")).andExpect(status().isOk());

        when(operationApi.publishHomeConfiguration(any())).thenReturn(4L);
        adminMvc.perform(put("/api/v1/admin/home")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"channel\":\"APP\",\"configName\":\"default\"}"))
                .andExpect(status().isOk());

        when(operationApi.createAppVersion(any())).thenReturn(5L);
        adminMvc.perform(post("/api/v1/admin/version")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"platform\":\"ANDROID\",\"versionName\":\"1.0\",\"versionCode\":100,\"releaseChannel\":\"FULL\",\"downloadUrl\":\"http://d\"}"))
                .andExpect(status().isOk());

        doNothing().when(operationApi).grayReleaseVersion(any());
        adminMvc.perform(post("/api/v1/admin/version/5/gray")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grayRatio\":10}"))
                .andExpect(status().isOk());

        doNothing().when(operationApi).fullReleaseVersion(any());
        adminMvc.perform(post("/api/v1/admin/version/5/release")).andExpect(status().isOk());

        ImportResultDTO importResult = new ImportResultDTO();
        importResult.setSuccessCount(1);
        when(operationApi.importSensitiveWords(any())).thenReturn(importResult);
        adminMvc.perform(post("/api/v1/admin/sensitive-word/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"words\":[\"bad\"],\"category\":\"DEFAULT\"}"))
                .andExpect(status().isOk());

        when(operationQueryApi.matchSensitiveWords(any())).thenReturn(new SensitiveMatchDTO());
        adminMvc.perform(post("/api/v1/admin/sensitive-word/match")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"hello\"}"))
                .andExpect(status().isOk());
    }
}
