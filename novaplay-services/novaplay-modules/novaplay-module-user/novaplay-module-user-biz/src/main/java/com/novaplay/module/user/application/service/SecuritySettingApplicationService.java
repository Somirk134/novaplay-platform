package com.novaplay.module.user.application.service;

import com.novaplay.module.user.application.assembler.UserAssembler;
import com.novaplay.module.user.application.command.ChangePayPasswordCommand;
import com.novaplay.module.user.application.command.ChangeWithdrawPasswordCommand;
import com.novaplay.module.user.application.command.SetPayPasswordCommand;
import com.novaplay.module.user.application.command.SetWithdrawPasswordCommand;
import com.novaplay.module.user.application.command.VerifyPayPasswordCommand;
import com.novaplay.module.user.application.command.VerifyWithdrawPasswordCommand;
import com.novaplay.module.user.application.dto.SecuritySettingDTO;
import com.novaplay.module.user.application.query.SecuritySettingQuery;
import com.novaplay.module.user.application.support.UserFinder;
import com.novaplay.module.user.domain.gateway.SecurityPasswordHasher;
import com.novaplay.module.user.domain.model.UserSecuritySetting;
import com.novaplay.module.user.domain.model.vo.SecurityPassword;
import com.novaplay.module.user.domain.repository.UserSecuritySettingRepository;
import com.novaplay.module.user.domain.service.SecurityDomainService;
import com.novaplay.module.user.domain.service.SecurityPasswordPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pay/withdraw password use cases (安全设置, 003 §5.2.5).
 */
@Service
@RequiredArgsConstructor
public class SecuritySettingApplicationService {

    private final UserSecuritySettingRepository securitySettingRepository;
    private final UserFinder userFinder;
    private final UserAssembler userAssembler;
    private final SecurityPasswordPolicy securityPasswordPolicy;
    private final SecurityPasswordHasher securityPasswordHasher;
    private final SecurityDomainService securityDomainService;

    /**
     * 查询安全设置（仅返回是否已设置，不回显密码）.
     */
    public SecuritySettingDTO getSecuritySetting(SecuritySettingQuery query) {
        return userAssembler.toSecuritySettingDTO(
                userFinder.loadOrInitSecuritySetting(query.userId()));
    }

    /**
     * 首次设置支付密码.
     */
    @Transactional
    public SecuritySettingDTO setPayPassword(Long userId, SetPayPasswordCommand command) {
        UserSecuritySetting setting = userFinder.loadOrInitSecuritySetting(userId);
        SecurityPassword password = SecurityPassword.of(command.password());
        securityPasswordPolicy.validate(password);
        setting.setPayPassword(securityPasswordHasher.hash(password));
        persist(setting);
        return userAssembler.toSecuritySettingDTO(setting);
    }

    /**
     * 修改支付密码.
     */
    @Transactional
    public SecuritySettingDTO changePayPassword(Long userId, ChangePayPasswordCommand command) {
        UserSecuritySetting setting = userFinder.loadOrInitSecuritySetting(userId);
        securityDomainService.verifyPayPassword(setting, SecurityPassword.of(command.oldPassword()));
        SecurityPassword newPassword = SecurityPassword.of(command.newPassword());
        securityPasswordPolicy.validate(newPassword);
        setting.changePayPassword(securityPasswordHasher.hash(newPassword));
        persist(setting);
        return userAssembler.toSecuritySettingDTO(setting);
    }

    /**
     * 首次设置提现密码.
     */
    @Transactional
    public SecuritySettingDTO setWithdrawPassword(Long userId, SetWithdrawPasswordCommand command) {
        UserSecuritySetting setting = userFinder.loadOrInitSecuritySetting(userId);
        SecurityPassword password = SecurityPassword.of(command.password());
        securityPasswordPolicy.validate(password);
        setting.setWithdrawPassword(securityPasswordHasher.hash(password));
        persist(setting);
        return userAssembler.toSecuritySettingDTO(setting);
    }

    /**
     * 修改提现密码.
     */
    @Transactional
    public SecuritySettingDTO changeWithdrawPassword(Long userId, ChangeWithdrawPasswordCommand command) {
        UserSecuritySetting setting = userFinder.loadOrInitSecuritySetting(userId);
        securityDomainService.verifyWithdrawPassword(setting, SecurityPassword.of(command.oldPassword()));
        SecurityPassword newPassword = SecurityPassword.of(command.newPassword());
        securityPasswordPolicy.validate(newPassword);
        setting.changeWithdrawPassword(securityPasswordHasher.hash(newPassword));
        persist(setting);
        return userAssembler.toSecuritySettingDTO(setting);
    }

    /**
     * 校验支付密码（供钱包/订单域调用）.
     */
    public void verifyPayPassword(Long userId, VerifyPayPasswordCommand command) {
        UserSecuritySetting setting = userFinder.loadOrInitSecuritySetting(userId);
        securityDomainService.verifyPayPassword(setting, SecurityPassword.of(command.password()));
    }

    /**
     * 校验提现密码（供钱包域调用）.
     */
    public void verifyWithdrawPassword(Long userId, VerifyWithdrawPasswordCommand command) {
        UserSecuritySetting setting = userFinder.loadOrInitSecuritySetting(userId);
        securityDomainService.verifyWithdrawPassword(setting, SecurityPassword.of(command.password()));
    }

    private void persist(UserSecuritySetting setting) {
        if (setting.getId() == null) {
            securitySettingRepository.save(setting);
        } else {
            securitySettingRepository.update(setting);
        }
    }
}
