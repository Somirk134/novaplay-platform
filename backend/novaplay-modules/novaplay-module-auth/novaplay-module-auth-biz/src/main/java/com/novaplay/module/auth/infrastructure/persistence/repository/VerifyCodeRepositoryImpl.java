package com.novaplay.module.auth.infrastructure.persistence.repository;

import com.novaplay.module.auth.domain.enums.ReceiverType;
import com.novaplay.module.auth.domain.enums.VerifyCodeBizType;
import com.novaplay.module.auth.domain.model.VerificationCode;
import com.novaplay.module.auth.domain.repository.VerifyCodeRepository;
import com.novaplay.module.auth.infrastructure.persistence.dataobject.AuthVerifyCodeDO;
import com.novaplay.module.auth.infrastructure.persistence.mapper.AuthVerifyCodeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

/**
 * Verify code audit repository backed by auth_verify_code.
 */
@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class VerifyCodeRepositoryImpl implements VerifyCodeRepository {

    private final AuthVerifyCodeMapper mapper;

    @Override
    public VerificationCode save(VerificationCode code) {
        AuthVerifyCodeDO d = toDataObject(code);
        mapper.insert(d);
        return toDomain(d);
    }

    @Override
    public void update(VerificationCode code) {
        AuthVerifyCodeDO d = toDataObject(code);
        d.setId(code.getId());
        mapper.updateById(d);
    }

    private AuthVerifyCodeDO toDataObject(VerificationCode code) {
        AuthVerifyCodeDO d = new AuthVerifyCodeDO();
        d.setReceiver(code.getReceiver());
        d.setReceiverType(code.getReceiverType() == null ? null : code.getReceiverType().name());
        d.setCode(code.getCode());
        d.setBizType(code.getBizType() == null ? null : code.getBizType().name());
        d.setExpireAt(code.getExpireAt());
        d.setUsed(code.isUsed());
        d.setSendIp(code.getSendIp());
        return d;
    }

    private VerificationCode toDomain(AuthVerifyCodeDO d) {
        return VerificationCode.builder()
                .id(d.getId())
                .receiver(d.getReceiver())
                .receiverType(d.getReceiverType() == null ? null : ReceiverType.valueOf(d.getReceiverType()))
                .code(d.getCode())
                .bizType(d.getBizType() == null ? null : VerifyCodeBizType.valueOf(d.getBizType()))
                .expireAt(d.getExpireAt())
                .used(Boolean.TRUE.equals(d.getUsed()))
                .sendIp(d.getSendIp())
                .build();
    }
}
