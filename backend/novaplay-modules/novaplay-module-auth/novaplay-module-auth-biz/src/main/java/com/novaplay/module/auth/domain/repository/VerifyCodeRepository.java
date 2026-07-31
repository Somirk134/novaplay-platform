package com.novaplay.module.auth.domain.repository;

import com.novaplay.module.auth.domain.model.VerificationCode;

/**
 * Verify code audit repository (auth_verify_code). The hot check path
 * runs through Redis; the table keeps the audit trail.
 */
public interface VerifyCodeRepository {

    VerificationCode save(VerificationCode code);

    void update(VerificationCode code);
}
