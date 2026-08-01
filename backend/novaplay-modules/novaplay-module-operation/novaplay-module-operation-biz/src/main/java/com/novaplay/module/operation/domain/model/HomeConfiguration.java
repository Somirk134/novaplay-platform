package com.novaplay.module.operation.domain.model;

import com.novaplay.module.operation.domain.enums.HomeConfigStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class HomeConfiguration {
    @Builder.Default private List<HomeModule> modules = new ArrayList<>();
    private Long id;
    private String channel;
    private String configName;
    private HomeConfigStatus status;
    private String tabConfigJson;
    private String feedConfigJson;
    private String decorationJson;
    private LocalDateTime publishedAt;
    private String extJson;
    private boolean deleted;

    public static HomeConfiguration draft(String channel, String configName) {
        return HomeConfiguration.builder()
                .channel(channel).configName(configName).status(HomeConfigStatus.DRAFT)
                .modules(new ArrayList<>()).deleted(false).build();
    }

    public void publish(LocalDateTime now) {
        status = HomeConfigStatus.PUBLISHED;
        publishedAt = now;
    }

    public void setModules(List<HomeModule> modules) {
        this.modules.clear();
        this.modules.addAll(modules);
    }
}
