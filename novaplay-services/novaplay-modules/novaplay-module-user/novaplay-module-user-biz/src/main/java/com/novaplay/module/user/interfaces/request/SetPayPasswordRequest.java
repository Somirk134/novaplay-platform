package com.novaplay.module.user.interfaces.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * First-time pay password setup request.
 */
@Data
public class SetPayPasswordRequest {

    @NotBlank
    private String password;
}
