package com.novaplay.module.user.application.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * Security settings VO for assembler output (flags only, no hashes).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SecuritySettingVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private boolean payPasswordSet;
    private boolean withdrawPasswordSet;
}
