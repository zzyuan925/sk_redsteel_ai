package com.sk.redsteel.common.utils;

import com.sk.redsteel.common.constant.LogConstants;
import jakarta.servlet.http.HttpServletRequest;

import java.util.regex.Pattern;

/**
 * IP 工具类
 *
 * @author zzy
 */
public class IpUtils {

    private static final Pattern IPV4_PATTERN = Pattern.compile(
            "^(25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)"
                    + "(\\.(25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)){3}$"
    );

    private static final String LOCALHOST_IPV4 = "127.0.0.1";
    private static final String IPV6_LOCALHOST = "0:0:0:0:0:0:0:1";
    private static final String IPV6_SHORT_LOCALHOST = "::1";
    private static final String IPV4_MAPPED_IPV6_PREFIX = "::ffff:";

    private IpUtils() {
    }

    /**
     * 获取客户端真实 IP
     *
     * 说明：
     * 1. 如果项目部署在 Nginx、网关后面，优先从代理请求头获取
     * 2. X-Forwarded-For 可能是多个 IP，取第一个有效 IPv4
     * 3. localhost IPv6 转为 127.0.0.1，其余 IPv6 返回 unknown，避免日志里混入 IPv6
     */
    public static String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return LogConstants.UNKNOWN;
        }

        String[] headers = {
                LogConstants.HEADER_X_FORWARDED_FOR,
                LogConstants.HEADER_X_REAL_IP,
                LogConstants.HEADER_PROXY_CLIENT_IP,
                LogConstants.HEADER_WL_PROXY_CLIENT_IP,
                LogConstants.HEADER_HTTP_CLIENT_IP,
                LogConstants.HEADER_HTTP_X_FORWARDED_FOR
        };

        for (String header : headers) {
            String ip = parseIp(request.getHeader(header));
            if (hasRealIpv4(ip)) {
                return ip;
            }
        }

        String remoteAddr = parseIp(request.getRemoteAddr());
        return hasRealIpv4(remoteAddr) ? remoteAddr : LogConstants.UNKNOWN;
    }

    private static String parseIp(String value) {
        if (!hasValue(value)) {
            return LogConstants.UNKNOWN;
        }

        String[] candidates = value.split(",");
        for (String candidate : candidates) {
            String ip = normalizeIp(candidate);
            if (hasRealIpv4(ip)) {
                return ip;
            }
        }

        return LogConstants.UNKNOWN;
    }

    private static String normalizeIp(String value) {
        if (!hasValue(value)) {
            return LogConstants.UNKNOWN;
        }

        String ip = value.trim();
        if (IPV6_LOCALHOST.equals(ip) || IPV6_SHORT_LOCALHOST.equals(ip)) {
            return LOCALHOST_IPV4;
        }

        String lowerIp = ip.toLowerCase();
        if (lowerIp.startsWith(IPV4_MAPPED_IPV6_PREFIX)) {
            ip = ip.substring(IPV4_MAPPED_IPV6_PREFIX.length());
        }

        int portSeparatorIndex = ip.lastIndexOf(':');
        if (portSeparatorIndex > -1 && ip.indexOf(':') == portSeparatorIndex) {
            ip = ip.substring(0, portSeparatorIndex);
        }

        return ip;
    }

    private static boolean hasRealIpv4(String ip) {
        return hasValue(ip) && IPV4_PATTERN.matcher(ip).matches();
    }

    private static boolean hasValue(String value) {
        return value != null
                && !value.isBlank()
                && !LogConstants.UNKNOWN.equalsIgnoreCase(value.trim());
    }
}
