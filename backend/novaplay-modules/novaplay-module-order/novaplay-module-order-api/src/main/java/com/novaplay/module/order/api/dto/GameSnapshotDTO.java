package com.novaplay.module.order.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class GameSnapshotDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long gameId;
    private String gameCode;
    private String gameName;
    private String iconUrl;
}
