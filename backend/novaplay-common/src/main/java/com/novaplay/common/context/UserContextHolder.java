package com.novaplay.common.context;

import java.util.Optional;

/**
 * Thread-bound holder for the current {@link UserContext}.
 *
 * <p>Populated by the security layer at the beginning of a request and
 * cleared at the end. Never leaks across threads unless explicitly
 * propagated by the async task decorator.
 */
public final class UserContextHolder {

    private static final ThreadLocal<UserContext> CONTEXT = new ThreadLocal<>();

    private UserContextHolder() {
    }

    public static void set(UserContext context) {
        CONTEXT.set(context);
    }

    public static UserContext get() {
        return CONTEXT.get();
    }

    public static Optional<UserContext> current() {
        return Optional.ofNullable(CONTEXT.get());
    }

    public static Long getUserId() {
        UserContext context = CONTEXT.get();
        return context == null ? null : context.getUserId();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
