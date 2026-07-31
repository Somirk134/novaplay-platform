package com.novaplay.module.auth.domain.model.vo;

import com.novaplay.common.exception.ParameterException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Domain value objects: format guards and masking rules.
 */
class ValueObjectsTest {

    @Test
    @DisplayName("PhoneNumber.of accepts a valid CN mobile and masks the middle digits")
    void phoneNumber_valid() {
        PhoneNumber phone = PhoneNumber.of("13800138000");
        assertThat(phone.value()).isEqualTo("13800138000");
        assertThat(phone.masked()).isEqualTo("138****8000");
    }

    @Test
    @DisplayName("PhoneNumber.of rejects malformed numbers")
    void phoneNumber_invalid() {
        assertThrows(ParameterException.class, () -> PhoneNumber.of("1234"));
        assertThrows(ParameterException.class, () -> PhoneNumber.of("23800138000"));
        assertThrows(ParameterException.class, () -> PhoneNumber.of(null));
    }

    @Test
    @DisplayName("EmailAddress.of lower-cases the value and masks the local part")
    void emailAddress_valid() {
        EmailAddress email = EmailAddress.of("Alice@Example.COM");
        assertThat(email.value()).isEqualTo("alice@example.com");
        assertThat(email.masked()).isEqualTo("al***@example.com");
    }

    @Test
    @DisplayName("EmailAddress.of rejects malformed addresses")
    void emailAddress_invalid() {
        assertThrows(ParameterException.class, () -> EmailAddress.of("not-an-email"));
        assertThrows(ParameterException.class, () -> EmailAddress.of(null));
    }

    @Test
    @DisplayName("RawPassword.of rejects blank input and never leaks the value in toString")
    void rawPassword() {
        RawPassword password = RawPassword.of("Secret123");
        assertThat(password.value()).isEqualTo("Secret123");
        assertThat(password.length()).isEqualTo(9);
        assertThat(password.toString()).doesNotContain("Secret123");
        assertThrows(ParameterException.class, () -> RawPassword.of("  "));
        assertThrows(ParameterException.class, () -> RawPassword.of(null));
    }

    @Test
    @DisplayName("DeviceInfo.isPresent requires a non-blank device id")
    void deviceInfo() {
        assertThat(new DeviceInfo("d1", "iPhone", "APP").isPresent()).isTrue();
        assertThat(new DeviceInfo(" ", "iPhone", "APP").isPresent()).isFalse();
        assertThat(new DeviceInfo(null, null, null).isPresent()).isFalse();
    }
}
