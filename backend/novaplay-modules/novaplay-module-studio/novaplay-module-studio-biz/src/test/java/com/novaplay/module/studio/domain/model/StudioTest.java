package com.novaplay.module.studio.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.studio.domain.enums.StudioErrorCode;
import com.novaplay.module.studio.domain.enums.StudioStatus;
import com.novaplay.module.studio.domain.model.vo.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudioTest {

    private Studio pending() {
        return StudioFactory.createPending(1L, StudioNo.of("S1001"), StudioName.ofNullable("测试工作室"));
    }

    @Test
    @DisplayName("factory creates PENDING studio")
    void factory_defaults() {
        Studio s = pending();
        assertThat(s.getStatus()).isEqualTo(StudioStatus.PENDING);
        assertThat(s.getLevel()).isEqualTo(1);
    }

    @Test
    @DisplayName("approve transitions PENDING to ACTIVE")
    void approve() {
        Studio s = pending();
        s.approve(LocalDateTime.now());
        assertThat(s.getStatus()).isEqualTo(StudioStatus.ACTIVE);
    }

    @Test
    @DisplayName("disable and enable lifecycle")
    void disableEnable() {
        Studio s = pending();
        s.approve(LocalDateTime.now());
        s.disable();
        assertThat(s.getStatus()).isEqualTo(StudioStatus.SUSPENDED);
        s.enable();
        assertThat(s.getStatus()).isEqualTo(StudioStatus.ACTIVE);
    }

    @Test
    @DisplayName("ban and restore lifecycle")
    void banRestore() {
        Studio s = pending();
        s.approve(LocalDateTime.now());
        s.ban("违规");
        assertThat(s.getStatus()).isEqualTo(StudioStatus.SUSPENDED);
        s.restore();
        assertThat(s.getStatus()).isEqualTo(StudioStatus.ACTIVE);
    }

    @Test
    @DisplayName("logo cover notice stored correctly")
    void mediaAndNotice() {
        Studio s = pending();
        s.approve(LocalDateTime.now());
        s.updateLogo(LogoUrl.ofNullable("https://cdn/logo.png"));
        s.updateCover(CoverUrl.ofNullable("https://cdn/cover.png"));
        s.updateNotice(Notice.ofNullable("欢迎加入"));
        assertThat(s.getLogoUrl().value()).contains("logo.png");
        assertThat(s.coverUrl().value()).contains("cover.png");
        assertThat(s.notice().value()).isEqualTo("欢迎加入");
    }

    @Test
    @DisplayName("dissolve marks studio dissolved")
    void dissolve() {
        Studio s = pending();
        s.approve(LocalDateTime.now());
        s.dissolve();
        assertThat(s.getStatus()).isEqualTo(StudioStatus.DISSOLVED);
    }

    @Test
    @DisplayName("dissolve on dissolved throws")
    void invalidDissolve() {
        Studio s = pending();
        s.dissolve();
        BusinessException ex = assertThrows(BusinessException.class, () -> s.dissolve());
        assertThat(ex.getCode()).isEqualTo(StudioErrorCode.INVALID_STUDIO_STATUS.getCode());
    }
}
