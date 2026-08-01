package com.novaplay.module.studio.application.command;

import lombok.Data;

import java.util.List;

@Data
public class SortMembersCommand {
    private Long studioId;
    private List<MemberSortItem> items;

    @Data
    public static class MemberSortItem {
        private Long companionId;
        private Integer sortOrder;
    }
}
