package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;


@Data
public class PublishAnnouncementCommand implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String title;
    private String content;
    private String category;
    private Boolean pinned;
    private String coverUrl;
}
