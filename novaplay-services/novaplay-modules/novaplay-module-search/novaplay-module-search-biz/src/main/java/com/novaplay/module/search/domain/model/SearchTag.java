package com.novaplay.module.search.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.search.domain.enums.SearchErrorCode;
import com.novaplay.module.search.domain.enums.SearchTagSource;
import com.novaplay.module.search.domain.enums.SearchTagStatus;
import com.novaplay.module.search.domain.enums.TargetType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SearchTag {
    @Builder.Default private List<TagRelation> relations = new ArrayList<>();
    private Long id;
    private String tagCode;
    private String tagName;
    private String tagGroup;
    private String iconUrl;
    private String color;
    private int sortOrder;
    private SearchTagSource source;
    private SearchTagStatus status;
    private String description;
    private String extJson;

    public static SearchTag create(String tagCode, String tagName, SearchTagSource source) {
        return SearchTag.builder()
                .tagCode(tagCode)
                .tagName(tagName)
                .sortOrder(0)
                .source(source)
                .status(SearchTagStatus.ENABLED)
                .relations(new ArrayList<>())
                .build();
    }

    public void update(String tagName, SearchTagStatus status) {
        if (tagName != null && !tagName.isBlank()) this.tagName = tagName;
        if (status != null) this.status = status;
    }

    public void disable() {
        if (status == SearchTagStatus.DISABLED) {
            throw new BusinessException(SearchErrorCode.INVALID_TAG_STATUS);
        }
        status = SearchTagStatus.DISABLED;
    }

    public TagRelation bind(TargetType targetType, Long targetId, SearchTagSource tagSource) {
        boolean exists = relations.stream().anyMatch(r ->
                r.getTargetType() == targetType && r.getTargetId().equals(targetId));
        if (exists) {
            throw new BusinessException(SearchErrorCode.DUPLICATE_TAG_RELATION);
        }
        TagRelation relation = TagRelation.builder()
                .tagId(id).targetType(targetType).targetId(targetId)
                .tagSource(tagSource).weight(0).build();
        relations.add(relation);
        return relation;
    }
}
