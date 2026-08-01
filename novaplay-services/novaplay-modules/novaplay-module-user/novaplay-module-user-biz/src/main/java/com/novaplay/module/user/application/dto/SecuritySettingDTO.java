package com.novaplay.module.user.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * Security settings view: only set flags are exposed, never hashes.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SecuritySettingDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private boolean payPasswordSet;
    private boolean withdrawPasswordSet;
}
