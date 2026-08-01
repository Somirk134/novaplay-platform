package com.novaplay.module.governance.infrastructure.support;

/**
 * Governance MQ constants (Freeze §23.5.3).
 */
public final class GovernanceMqConstants {

    private GovernanceMqConstants() {
    }

    public static final String GOVERNANCE_EXCHANGE = "novaplay.governance.exchange";
    public static final String REPORT_DLQ = "novaplay.governance.report.dlq";
}
