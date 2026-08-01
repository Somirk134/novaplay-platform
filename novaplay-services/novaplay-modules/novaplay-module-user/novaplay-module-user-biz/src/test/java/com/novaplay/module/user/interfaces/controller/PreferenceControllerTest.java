package com.novaplay.module.user.interfaces.controller;

import com.novaplay.module.user.application.command.UpdateNotificationCommand;
import com.novaplay.module.user.application.command.UpdatePrivacyCommand;
import com.novaplay.module.user.application.dto.PreferenceDTO;
import com.novaplay.module.user.application.dto.PrivacySettingsDTO;
import com.novaplay.module.user.application.service.PreferenceApplicationService;
import com.novaplay.module.user.application.support.CurrentUserResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Preference endpoints: read, notification patch and the full privacy
 * replacement including bean validation of the mandatory switches.
 */
@ExtendWith(MockitoExtension.class)
class PreferenceControllerTest {

    @Mock
    private PreferenceApplicationService preferenceApplicationService;
    @Mock
    private CurrentUserResolver currentUserResolver;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new PreferenceController(preferenceApplicationService, currentUserResolver)).build();
    }

    private PreferenceDTO preference() {
        return PreferenceDTO.builder()
                .notifyOrder(true).notifyActivity(false).notifySocial(true)
                .privacy(PrivacySettingsDTO.builder()
                        .homepagePublic(true).profilePublic(true).showOnlineStatus(true)
                        .allowSearch(true).allowDirectMessage(true).allowFollow(true)
                        .allowInvite(true).build())
                .build();
    }

    @Test
    @DisplayName("GET returns the preference view of the current user")
    void getPreference() throws Exception {
        when(currentUserResolver.requireUserId()).thenReturn(1L);
        when(preferenceApplicationService.getPreference(1L)).thenReturn(preference());

        mockMvc.perform(get("/api/v1/users/me/preference"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.notifyOrder").value(true))
                .andExpect(jsonPath("$.data.notifyActivity").value(false))
                .andExpect(jsonPath("$.data.privacy.allowFollow").value(true));
    }

    @Test
    @DisplayName("PUT notification forwards the partial switches and DND window")
    void updateNotification() throws Exception {
        when(currentUserResolver.requireUserId()).thenReturn(1L);
        when(preferenceApplicationService.updateNotification(
                eq(1L), any(UpdateNotificationCommand.class))).thenReturn(preference());

        mockMvc.perform(put("/api/v1/users/me/preference/notification")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"notifyActivity":false,
                                 "dndStartTime":"23:00:00","dndEndTime":"08:00:00"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        ArgumentCaptor<UpdateNotificationCommand> captor =
                ArgumentCaptor.forClass(UpdateNotificationCommand.class);
        verify(preferenceApplicationService).updateNotification(eq(1L), captor.capture());
        assertThat(captor.getValue().notifyOrder()).isNull();
        assertThat(captor.getValue().notifyActivity()).isFalse();
        assertThat(captor.getValue().dndStartTime()).isEqualTo(LocalTime.of(23, 0));
        assertThat(captor.getValue().dndEndTime()).isEqualTo(LocalTime.of(8, 0));
    }

    @Test
    @DisplayName("PUT privacy replaces the whole settings block")
    void updatePrivacy() throws Exception {
        when(currentUserResolver.requireUserId()).thenReturn(1L);
        when(preferenceApplicationService.updatePrivacy(
                eq(1L), any(UpdatePrivacyCommand.class))).thenReturn(preference());

        mockMvc.perform(put("/api/v1/users/me/preference/privacy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"homepagePublic":true,"profilePublic":false,
                                 "showOnlineStatus":true,"allowSearch":true,
                                 "allowDirectMessage":false,"allowFollow":true,
                                 "allowInvite":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        ArgumentCaptor<UpdatePrivacyCommand> captor =
                ArgumentCaptor.forClass(UpdatePrivacyCommand.class);
        verify(preferenceApplicationService).updatePrivacy(eq(1L), captor.capture());
        assertThat(captor.getValue().profilePublic()).isFalse();
        assertThat(captor.getValue().allowDirectMessage()).isFalse();
        assertThat(captor.getValue().allowFollow()).isTrue();
    }

    @Test
    @DisplayName("PUT privacy with a missing mandatory switch fails validation")
    void updatePrivacy_missingSwitch() throws Exception {
        mockMvc.perform(put("/api/v1/users/me/preference/privacy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"homepagePublic\":true}"))
                .andExpect(status().isBadRequest());
    }
}
