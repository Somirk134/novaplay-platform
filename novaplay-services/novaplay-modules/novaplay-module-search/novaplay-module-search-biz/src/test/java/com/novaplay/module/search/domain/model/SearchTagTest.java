package com.novaplay.module.search.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.search.domain.enums.SearchTagSource;
import com.novaplay.module.search.domain.enums.TargetType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SearchTagTest {
    @Test
    @DisplayName("bind creates relation")
    void bind() {
        SearchTag tag = SearchTagFactory.create("SKILL", "技术流");
        tag.bind(TargetType.COMPANION, 100L, SearchTagSource.MANUAL);
        assertThat(tag.getRelations()).hasSize(1);
    }

    @Test
    @DisplayName("duplicate bind throws")
    void duplicateBind() {
        SearchTag tag = SearchTagFactory.create("SKILL", "技术流");
        tag.bind(TargetType.COMPANION, 100L, SearchTagSource.MANUAL);
        assertThrows(BusinessException.class, () -> tag.bind(TargetType.COMPANION, 100L, SearchTagSource.MANUAL));
    }

    @Test
    @DisplayName("disable updates status")
    void disable() {
        SearchTag tag = SearchTagFactory.create("VOICE", "声优");
        tag.disable();
        assertThat(tag.getStatus().name()).isEqualTo("DISABLED");
        assertThrows(BusinessException.class, tag::disable);
    }
}
