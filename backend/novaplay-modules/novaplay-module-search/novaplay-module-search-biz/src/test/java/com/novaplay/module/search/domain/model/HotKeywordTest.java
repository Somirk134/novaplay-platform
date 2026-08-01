package com.novaplay.module.search.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.search.domain.enums.HotKeywordSource;
import com.novaplay.module.search.domain.enums.SearchType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HotKeywordTest {
    @Test
    @DisplayName("incrementSearch updates score")
    void increment() {
        HotKeyword kw = HotKeywordFactory.createAuto("hello", SearchType.GLOBAL, LocalDateTime.now());
        kw.incrementSearch(3, LocalDateTime.now());
        assertThat(kw.getHotScore().getSearchCount()).isEqualTo(3);
        assertThat(kw.isEnabled()).isTrue();
    }

    @Test
    @DisplayName("pin marks manual source")
    void pin() {
        HotKeyword kw = HotKeywordFactory.createAuto("hello", SearchType.GAME, LocalDateTime.now());
        kw.pin();
        assertThat(kw.isPinned()).isTrue();
        assertThat(kw.getSource()).isEqualTo(HotKeywordSource.MANUAL);
    }

    @Test
    @DisplayName("disable twice throws")
    void disableTwice() {
        HotKeyword kw = HotKeywordFactory.createAuto("hello", SearchType.GLOBAL, LocalDateTime.now());
        kw.disable();
        assertThat(kw.isEnabled()).isFalse();
        assertThrows(BusinessException.class, kw::disable);
    }
}
