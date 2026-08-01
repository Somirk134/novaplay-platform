package com.novaplay.module.user.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalTime;

/**
 * Notification switches, DND window and privacy settings view
 * (通知设置/隐私设置).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreferenceDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private boolean notifyOrder;
    private boolean notifyActivity;
    private boolean notifySocial;
    private LocalTime dndStartTime;
    private LocalTime dndEndTime;
    private PrivacySettingsDTO privacy;
}
