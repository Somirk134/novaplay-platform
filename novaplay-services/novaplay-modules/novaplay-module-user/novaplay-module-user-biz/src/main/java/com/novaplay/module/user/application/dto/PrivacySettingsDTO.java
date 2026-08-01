package com.novaplay.module.user.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * Privacy settings view mirroring the domain value object.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrivacySettingsDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private boolean homepagePublic;
    private boolean profilePublic;
    private boolean showOnlineStatus;
    private boolean allowSearch;
    private boolean allowDirectMessage;
    private boolean allowFollow;
    private boolean allowInvite;
}
