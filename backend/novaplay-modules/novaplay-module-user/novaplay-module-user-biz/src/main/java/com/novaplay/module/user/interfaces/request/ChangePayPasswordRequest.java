package com.novaplay.module.user.interfaces.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Pay password change request.
 */
@Data
public class ChangePayPasswordRequest {

    @NotBlank
    private String oldPassword;

    @NotBlank
    private String newPassword;
}
