package com.novaplay.module.operation.domain.model;

public final class HomeConfigurationFactory {
    private HomeConfigurationFactory() {}

    public static HomeConfiguration createDraft(String channel, String configName) {
        return HomeConfiguration.draft(channel, configName);
    }
}
