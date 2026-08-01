package com.novaplay.module.user.application.service;

import com.novaplay.module.user.application.assembler.UserAssembler;
import com.novaplay.module.user.application.command.ChangePayPasswordCommand;
import com.novaplay.module.user.application.command.SetPayPasswordCommand;
import com.novaplay.module.user.application.dto.SecuritySettingDTO;
import com.novaplay.module.user.application.support.UserFinder;
import com.novaplay.module.user.domain.gateway.SecurityPasswordHasher;
import com.novaplay.module.user.domain.model.UserSecuritySetting;
import com.novaplay.module.user.domain.repository.UserSecuritySettingRepository;
import com.novaplay.module.user.domain.service.SecurityDomainService;
import com.novaplay.module.user.domain.service.SecurityPasswordPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Security setting use cases: first-time setup and change with hashing.
 */
@ExtendWith(MockitoExtension.class)
class SecuritySettingApplicationServiceTest {

    @Mock
    private UserSecuritySettingRepository securitySettingRepository;
    @Mock
    private UserFinder userFinder;
    @Mock
    private UserAssembler userAssembler;
    @Mock
    private SecurityPasswordHasher securityPasswordHasher;

    private SecuritySettingApplicationService service;

    @BeforeEach
    void setUp() {
        SecurityPasswordPolicy policy = new SecurityPasswordPolicy();
        SecurityDomainService domainService = new SecurityDomainService(securityPasswordHasher);
        service = new SecuritySettingApplicationService(
                securitySettingRepository, userFinder, userAssembler,
                policy, securityPasswordHasher, domainService);
    }

    @Test
    @DisplayName("setPayPassword hashes and persists the password")
    void setPayPassword() {
        UserSecuritySetting setting = UserSecuritySetting.defaultsFor(1L);
        when(userFinder.loadOrInitSecuritySetting(1L)).thenReturn(setting);
        when(securityPasswordHasher.hash(any())).thenReturn("bcrypt-hash");
        when(userAssembler.toSecuritySettingDTO(setting)).thenReturn(
                SecuritySettingDTO.builder().payPasswordSet(true).withdrawPasswordSet(false).build());

        SecuritySettingDTO result = service.setPayPassword(1L, new SetPayPasswordCommand("123456"));

        assertThat(result.isPayPasswordSet()).isTrue();
        verify(securitySettingRepository).save(setting);
        assertThat(setting.isPayPasswordSet()).isTrue();
        assertThat(setting.getPayPasswordHash()).isEqualTo("bcrypt-hash");
    }

    @Test
    @DisplayName("changePayPassword verifies old password and updates hash")
    void changePayPassword() {
        UserSecuritySetting setting = UserSecuritySetting.builder()
                .id(10L)
                .userId(1L)
                .payPasswordHash("old-hash")
                .payPasswordSet(true)
                .withdrawPasswordSet(false)
                .build();
        when(userFinder.loadOrInitSecuritySetting(1L)).thenReturn(setting);
        when(securityPasswordHasher.matches(any(), eq("old-hash"))).thenReturn(true);
        when(securityPasswordHasher.hash(any())).thenReturn("new-hash");
        when(userAssembler.toSecuritySettingDTO(setting)).thenReturn(
                SecuritySettingDTO.builder().payPasswordSet(true).withdrawPasswordSet(false).build());

        service.changePayPassword(1L, new ChangePayPasswordCommand("123456", "654321"));

        verify(securitySettingRepository).update(setting);
        assertThat(setting.getPayPasswordHash()).isEqualTo("new-hash");
    }
}
