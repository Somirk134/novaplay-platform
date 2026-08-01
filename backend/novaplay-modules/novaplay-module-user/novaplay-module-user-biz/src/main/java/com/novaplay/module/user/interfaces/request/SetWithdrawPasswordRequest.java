package com.novaplay.module.user.interfaces.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * First-time withdraw password setup request.
 */
@Data
public class SetWithdrawPasswordRequest {

    @NotBlank
    private String password;
}
