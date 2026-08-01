package com.novaplay.module.studio.interfaces.web.request;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String studioName;
    private String intro;
    private String logoUrl;
    private String coverUrl;
}
