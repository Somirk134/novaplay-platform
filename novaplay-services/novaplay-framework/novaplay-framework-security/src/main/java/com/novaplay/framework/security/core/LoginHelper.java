package com.novaplay.framework.security.core;

import cn.dev33.satoken.stp.StpUtil;
import com.novaplay.common.context.UserContext;
import com.novaplay.common.context.UserContextHolder;

/**
 * Login lifecycle helper on top of Sa-Token.
 *
 * <p>Business auth services call {@link #login(UserContext)} after
 * credential verification; the context is stored in the Sa-Token session
 * and restored on each request by the login context filter.
 */
public final class LoginHelper {

    /**
     * Sa-Token session key holding the serialized {@link UserContext}.
     */
    public static final String SESSION_USER_KEY = "novaplay:user-context";

    private LoginHelper() {
    }

    /**
     * Perform login and bind the user context to the Sa-Token session.
     */
    public static void login(UserContext context) {
        StpUtil.login(context.getUserId());
        StpUtil.getSession().set(SESSION_USER_KEY, context);
        UserContextHolder.set(context);
    }

    public static void logout() {
        if (StpUtil.isLogin()) {
            StpUtil.logout();
        }
        UserContextHolder.clear();
    }

    public static boolean isLogin() {
        return StpUtil.isLogin();
    }

    public static Long getUserId() {
        return StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
    }

    public static String getToken() {
        return StpUtil.getTokenValue();
    }

    /**
     * Load the user context bound at login time, or {@code null} when not
     * logged in.
     */
    public static UserContext loadUserContext() {
        if (!StpUtil.isLogin()) {
            return null;
        }
        Object value = StpUtil.getSession().get(SESSION_USER_KEY);
        return value instanceof UserContext context ? context : null;
    }
}
