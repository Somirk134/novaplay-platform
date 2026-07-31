package com.novaplay.framework.web.filter;

import com.novaplay.framework.web.support.ServletUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Access log filter: one structured line per request with method, uri,
 * status, client IP and cost. Actuator endpoints are excluded.
 */
@Slf4j
public class RequestLogFilter extends OncePerRequestFilter {

    private static final String ACTUATOR_PREFIX = "/actuator";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().startsWith(ACTUATOR_PREFIX);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        long start = System.currentTimeMillis();
        try {
            filterChain.doFilter(request, response);
        } finally {
            long cost = System.currentTimeMillis() - start;
            log.info("HTTP {} {} status={} ip={} cost={}ms",
                    request.getMethod(), request.getRequestURI(),
                    response.getStatus(), ServletUtils.getClientIp(request), cost);
        }
    }
}
