package com.novaplay.module.operation.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class SensitiveWordTest {
    @Test
    @DisplayName("create normalizes word")
    void normalize() {
        SensitiveWord w = SensitiveWordFactory.create("BadWord", "OTHER", "WARN");
        assertThat(w.getWordNormalized()).isEqualTo("badword");
        assertThat(w.isEnabled()).isTrue();
    }
}
