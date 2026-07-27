package com.sk.redsteel.common.constant;

/**
 * @author zzy
 */
public class SecurityConstants {

    private SecurityConstants() {
    }

    public static final String[] PERMIT_ALL_URLS = {
            "/system/auth/login",
            "/ws/global",
            "/test/**",
            "/doc.html",
            "/webjars/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/favicon.ico",
            "/swagger-ui.html"
    };

    public static final String[] PERMIT_ALL_POST_URLS = {
            "/history"
    };
}
