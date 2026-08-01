package com.novaplay.module.user.interfaces.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Change the avatar; the file itself is uploaded through the OSS module,
 * only the resulting URL / object id is submitted here.
 */
@Data
public class ChangeAvatarRequest {

    @NotBlank(message = "头像地址不能为空")
    private String avatarUrl;

    private Long avatarOssId;
}
