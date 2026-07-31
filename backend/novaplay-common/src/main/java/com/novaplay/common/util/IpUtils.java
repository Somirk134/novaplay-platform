package com.novaplay.common.util;

import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.util.StrUtil;

/**
 * IP address utilities (string level; servlet extraction lives in
 * {@code novaplay-framework-web} ServletUtils).
 */
public final class IpUtils {

    public static final String LOCALHOST_IPV4 = "127.0.0.1";
    public static final String LOCALHOST_IPV6 = "0:0:0:0:0:0:0:1";
    public static final String UNKNOWN = "unknown";

    private IpUtils() {
    }

    public static boolean isUnknown(String ip) {
        return StrUtil.isBlank(ip) || UNKNOWN.equalsIgnoreCase(ip);
    }

    public static boolean isLocalhost(String ip) {
        return LOCALHOST_IPV4.equals(ip) || LOCALHOST_IPV6.equals(ip);
    }

    public static boolean isInnerIp(String ip) {
        if (isUnknown(ip)) {
            return false;
        }
        return isLocalhost(ip) || Ipv4Util.isInnerIP(ip);
    }

    /**
     * Extract the first IP from a comma separated X-Forwarded-For chain.
     */
    public static String firstIp(String forwardedFor) {
        if (isUnknown(forwardedFor)) {
            return null;
        }
        int index = forwardedFor.indexOf(',');
        String first = index > 0 ? forwardedFor.substring(0, index) : forwardedFor;
        return first.trim();
    }
}
