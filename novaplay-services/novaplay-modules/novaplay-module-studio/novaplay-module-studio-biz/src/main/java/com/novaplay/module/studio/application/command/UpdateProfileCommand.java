package com.novaplay.module.studio.application.command;

import lombok.Data;

@Data
public class UpdateProfileCommand {
    private Long studioId;
    private String studioName;
    private String intro;
    private String logoUrl;
    private String coverUrl;
}
