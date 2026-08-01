package com.novaplay.module.order.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class OrderSnapshotDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private UserSnapshotDTO user;
    private CompanionSnapshotDTO companion;
    private StudioSnapshotDTO studio;
    private GameSnapshotDTO game;
    private ServiceSnapshotDTO service;
    private PriceSnapshotDTO price;
    private List<String> skillNames;
    private List<String> tagNames;
}
