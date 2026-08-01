package com.novaplay.framework.web.support;

import com.novaplay.common.util.IpUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Servlet-layer helpers (client IP extraction, current request lookup).
 */
public final class ServletUtils {

    private static final String[] IP_HEADERS = {
            "X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP", "WL-Proxy-Client-IP"
    };

    private ServletUtils() {
    }

    /**
     * Resolve the real client IP, honoring common proxy headers.
     */
    public static String getClientIp(HttpServletRequest request) {
        for (String header : IP_HEADERS) {
            String ip = request.getHeader(header);
            if (!IpUtils.isUnknown(ip)) {
                String first = IpUtils.firstIp(ip);
                if (first != null) {
                    return first;
                }
            }
        }
        String remoteAddr = request.getRemoteAddr();
        return IpUtils.LOCALHOST_IPV6.equals(remoteAddr) ? IpUtils.LOCALHOST_IPV4 : remoteAddr;
    }

    /**
     * Current request bound to this thread, or {@code null} outside a request.
     */
    public static HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }
}
