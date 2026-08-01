package com.novaplay.framework.security.filter;

import com.novaplay.common.context.UserContext;
import com.novaplay.common.context.UserContextHolder;
import com.novaplay.framework.security.core.LoginHelper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Restores the login-time {@link UserContext} into the thread-bound
 * holder for each authenticated request, so downstream layers (audit
 * fill, operation log, business code) can read the operator without
 * touching Sa-Token directly.
 */
@Slf4j
public class LoginContextFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            UserContext context = resolveContext();
            if (context != null) {
                UserContextHolder.set(context);
            }
            filterChain.doFilter(request, response);
        } finally {
            UserContextHolder.clear();
        }
    }

    private UserContext resolveContext() {
        try {
            return LoginHelper.loadUserContext();
        } catch (Exception ex) {
            // Never block the request because of context restoration issues.
            log.debug("Login context restore skipped: {}", ex.getMessage());
            return null;
        }
    }
}
