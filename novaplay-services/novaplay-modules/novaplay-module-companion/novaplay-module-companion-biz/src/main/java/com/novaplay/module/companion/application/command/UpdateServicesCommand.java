package com.novaplay.module.companion.application.command;

import lombok.Data;

import java.util.List;

@Data
public class UpdateServicesCommand {
    private Long companionId;
    private List<ServiceItem> services;

    @Data
    public static class ServiceItem {
        private Long serviceId;
        private Long companionGameId;
        private Long gameId;
        private String serviceTitle;
        private String serviceDesc;
        private String coverUrl;
        private Integer sortOrder;
    }
}
