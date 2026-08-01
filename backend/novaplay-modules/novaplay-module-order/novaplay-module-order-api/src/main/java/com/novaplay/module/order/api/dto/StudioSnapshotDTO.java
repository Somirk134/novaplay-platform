package com.novaplay.module.order.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class StudioSnapshotDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long studioId;
    private String studioNo;
    private String studioName;
    private String logoUrl;
}
