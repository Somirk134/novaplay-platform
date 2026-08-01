package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.CompanionStatus;
import com.novaplay.module.companion.domain.model.vo.AvatarUrl;
import com.novaplay.module.companion.domain.model.vo.CompanionNo;
import com.novaplay.module.companion.domain.model.vo.CoverUrl;
import com.novaplay.module.companion.domain.model.vo.Intro;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CompanionTest {

    private Companion pending() {
        return CompanionFactory.createPending(1L, CompanionNo.of("C1001"));
    }

    @Test
    @DisplayName("factory creates PENDING companion")
    void factory_defaults() {
        Companion c = pending();
        assertThat(c.getStatus()).isEqualTo(CompanionStatus.PENDING);
        assertThat(c.getCompanionLevel()).isEqualTo(1);
    }

    @Test
    @DisplayName("approve transitions PENDING to CERTIFIED")
    void approve() {
        Companion c = pending();
        c.approve(LocalDateTime.now());
        assertThat(c.getStatus()).isEqualTo(CompanionStatus.CERTIFIED);
        assertThat(c.getCertifiedAt()).isNotNull();
    }

    @Test
    @DisplayName("ban and restore lifecycle")
    void banRestore() {
        Companion c = pending();
        c.approve(LocalDateTime.now());
        c.ban("违规", LocalDateTime.now());
        assertThat(c.getStatus()).isEqualTo(CompanionStatus.BANNED);
        c.restore();
        assertThat(c.getStatus()).isEqualTo(CompanionStatus.CERTIFIED);
    }

    @Test
    @DisplayName("avatar and cover stored in extJson")
    void extJsonMedia() {
        Companion c = pending();
        c.approve(LocalDateTime.now());
        c.updateAvatar(AvatarUrl.ofNullable("https://cdn/avatar.png"));
        c.updateCover(CoverUrl.ofNullable("https://cdn/cover.png"));
        assertThat(c.avatarUrl().value()).contains("avatar.png");
        assertThat(c.coverUrl().value()).contains("cover.png");
    }

    @Test
    @DisplayName("update intro on certified companion")
    void updateIntro() {
        Companion c = pending();
        c.approve(LocalDateTime.now());
        c.updateIntro(Intro.ofNullable("专业陪玩"));
        assertThat(c.getIntro().value()).isEqualTo("专业陪玩");
    }

    @Test
    @DisplayName("quit deactivates companion")
    void quit() {
        Companion c = pending();
        c.approve(LocalDateTime.now());
        c.quit();
        assertThat(c.getStatus()).isEqualTo(CompanionStatus.DEACTIVATED);
    }

    @Test
    @DisplayName("ban on deactivated throws")
    void invalidBan() {
        Companion c = pending();
        c.quit();
        BusinessException ex = assertThrows(BusinessException.class,
                () -> c.ban("x", LocalDateTime.now()));
        assertThat(ex.getCode()).isEqualTo(CompanionErrorCode.INVALID_COMPANION_STATUS.getCode());
    }
}
