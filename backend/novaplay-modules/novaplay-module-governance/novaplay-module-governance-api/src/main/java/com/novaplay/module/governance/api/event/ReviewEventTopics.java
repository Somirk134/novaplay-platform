package com.novaplay.module.governance.api.event;

/**
 * Review domain event routing keys on the unified domain events exchange.
 */
public final class ReviewEventTopics {

    private ReviewEventTopics() {
    }

    public static final String CREATED = "governance.review.created";
    public static final String UPDATED = "governance.review.updated";
    public static final String DELETED = "governance.review.deleted";
    public static final String LIKED = "governance.review.liked";
    public static final String REPORTED = "governance.review.reported";
    public static final String APPROVED = "governance.review.approved";
    public static final String REJECTED = "governance.review.rejected";
    public static final String REPLIED = "governance.review.replied";
    public static final String STATISTICS_CHANGED = "governance.review.statistics.changed";

    /** Legacy alias, equivalent to {@link #APPROVED}. */
    public static final String SUBMITTED = "review.submitted";
}
