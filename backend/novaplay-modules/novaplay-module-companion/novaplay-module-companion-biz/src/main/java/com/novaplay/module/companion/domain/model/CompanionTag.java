package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.TagStatus;
import com.novaplay.module.companion.domain.enums.TagType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CompanionTag {
    private Long id;
    private String tagCode;
    private String tagName;
    private TagType tagType;
    private String tagGroup;
    private String iconUrl;
    private int sortOrder;
    private TagStatus status;

    public static CompanionTag system(String code, String name, String group) {
        return CompanionTag.builder()
                .tagCode(code)
                .tagName(name)
                .tagType(TagType.SYSTEM)
                .tagGroup(group)
                .sortOrder(0)
                .status(TagStatus.ENABLED)
                .build();
    }
}
