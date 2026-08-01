package com.novaplay.module.governance.api.event;

/**
 * Report domain event routing keys (Freeze §23.5).
 */
public final class ReportEventTopics {

    private ReportEventTopics() {
    }

    public static final String CREATED = "governance.report.created";
    public static final String UPDATED = "governance.report.updated";
    public static final String CLOSED = "governance.report.closed";
}
