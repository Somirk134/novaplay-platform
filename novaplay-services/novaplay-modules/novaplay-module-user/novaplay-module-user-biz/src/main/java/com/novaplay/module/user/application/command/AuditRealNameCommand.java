package com.novaplay.module.user.application.command;

/**
 * Real-name audit outcome pushed by the (future) audit pipeline; only
 * the business transition is implemented in this phase.
 */
public record AuditRealNameCommand(Long applyId, boolean approved, String rejectReason) {
}
