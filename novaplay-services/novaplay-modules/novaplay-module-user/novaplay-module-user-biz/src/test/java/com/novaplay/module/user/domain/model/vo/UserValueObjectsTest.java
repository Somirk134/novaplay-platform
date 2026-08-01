package com.novaplay.module.user.domain.model.vo;

import com.novaplay.common.exception.ParameterException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Invariants of the user domain value objects: nickname normalization,
 * credit score clamping, id-card checksum and privacy defaults.
 */
class UserValueObjectsTest {

    @Nested
    class NicknameTest {

        @Test
        @DisplayName("of trims the raw value and keeps the content")
        void of_trims() {
            assertThat(Nickname.of("  Nova  ").value()).isEqualTo("Nova");
        }

        @Test
        @DisplayName("null, blank, oversized or whitespace-containing nicknames are rejected")
        void of_rejectsInvalid() {
            assertThrows(ParameterException.class, () -> Nickname.of(null));
            assertThrows(ParameterException.class, () -> Nickname.of("   "));
            assertThrows(ParameterException.class, () -> Nickname.of("a".repeat(33)));
            assertThrows(ParameterException.class, () -> Nickname.of("no va"));
        }

        @Test
        @DisplayName("equality is value based")
        void equality() {
            assertThat(Nickname.of("Nova")).isEqualTo(Nickname.of("Nova"))
                    .hasSameHashCodeAs(Nickname.of("Nova"));
        }
    }

    @Nested
    class CreditScoreTest {

        @Test
        @DisplayName("initial score is 100 per 003 §2.1")
        void initial_is100() {
            assertThat(CreditScore.initial().value()).isEqualTo(CreditScore.INITIAL);
        }

        @Test
        @DisplayName("increase and decrease are clamped to [0, 200]")
        void clamping() {
            assertThat(CreditScore.of(195).increase(10).value()).isEqualTo(CreditScore.MAX);
            assertThat(CreditScore.of(5).decrease(10).value()).isEqualTo(CreditScore.MIN);
        }

        @Test
        @DisplayName("negative deltas are treated by absolute value")
        void absoluteValue() {
            assertThat(CreditScore.of(100).increase(-10).value()).isEqualTo(110);
            assertThat(CreditScore.of(100).decrease(-10).value()).isEqualTo(90);
        }

        @Test
        @DisplayName("out-of-range construction is rejected")
        void of_rejectsOutOfRange() {
            assertThrows(ParameterException.class, () -> CreditScore.of(-1));
            assertThrows(ParameterException.class, () -> CreditScore.of(201));
        }
    }

    @Nested
    class IdCardNoTest {

        private static final String VALID = "11010519491231002X";

        @Test
        @DisplayName("a valid 18-digit number is accepted and upper-cased")
        void of_valid() {
            assertThat(IdCardNo.of("11010519491231002x").value()).isEqualTo(VALID);
        }

        @Test
        @DisplayName("format or checksum violations are rejected")
        void of_rejectsInvalid() {
            assertThrows(ParameterException.class, () -> IdCardNo.of(null));
            assertThrows(ParameterException.class, () -> IdCardNo.of("123"));
            assertThrows(ParameterException.class, () -> IdCardNo.of("110105194912310021"));
        }

        @Test
        @DisplayName("masked / toString never leak the middle digits")
        void masked_hidesMiddle() {
            IdCardNo idCard = IdCardNo.of(VALID);
            assertThat(idCard.masked()).startsWith("1101").endsWith("002X").contains("**");
            assertThat(idCard.toString()).doesNotContain("19491231");
        }
    }

    @Test
    @DisplayName("privacy defaults keep every switch open")
    void privacyDefaults_allOpen() {
        PrivacySettings defaults = PrivacySettings.defaults();
        assertThat(defaults.homepagePublic()).isTrue();
        assertThat(defaults.profilePublic()).isTrue();
        assertThat(defaults.showOnlineStatus()).isTrue();
        assertThat(defaults.allowSearch()).isTrue();
        assertThat(defaults.allowDirectMessage()).isTrue();
        assertThat(defaults.allowFollow()).isTrue();
        assertThat(defaults.allowInvite()).isTrue();
    }
}
