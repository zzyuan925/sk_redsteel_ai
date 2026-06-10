package com.sk.redsteel.common.websocket;

import com.sk.redsteel.common.constant.AuthConstants;
import com.sk.redsteel.common.enums.StatusEnum;
import com.sk.redsteel.security.JwtUtils;
import com.sk.redsteel.security.LoginUser;
import com.sk.redsteel.security.LoginUserCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Map;

/**
 * WebSocket 握手认证拦截器
 *
 * @author zzy
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthHandshakeInterceptor implements HandshakeInterceptor {

    public static final String WS_USER_ID = "WEBSOCKET_USER_ID";

    public static final String WS_USERNAME = "WEBSOCKET_USERNAME";

    private final JwtUtils jwtUtils;

    private final LoginUserCacheService loginUserCacheService;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request,
                                   ServerHttpResponse response,
                                   WebSocketHandler wsHandler,
                                   Map<String, Object> attributes) {
        String token = getToken(request);

        if (!StringUtils.hasText(token) || !jwtUtils.isTokenValid(token)) {
            log.warn("WebSocket握手失败：token无效");
            return false;
        }

        Long userId = jwtUtils.getUserId(token);
        LoginUser loginUser = loginUserCacheService.getLoginUser(userId);

        if (loginUser == null || !StatusEnum.isEnabled(loginUser.getStatus())) {
            log.warn("WebSocket握手失败：用户不存在或已禁用，userId={}", userId);
            return false;
        }

        attributes.put(WS_USER_ID, loginUser.getUserId());
        attributes.put(WS_USERNAME, loginUser.getUsername());

        log.info("WebSocket握手成功，userId={}，username={}", loginUser.getUserId(), loginUser.getUsername());
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request,
                               ServerHttpResponse response,
                               WebSocketHandler wsHandler,
                               Exception exception) {
        if (exception != null) {
            log.warn("WebSocket握手后异常", exception);
        }
    }

    private String getToken(ServerHttpRequest request) {
        // 浏览器原生 WebSocket 不方便传 Authorization header，所以优先支持 ?token=xxx
        String token = UriComponentsBuilder.fromUri(request.getURI())
                .build()
                .getQueryParams()
                .getFirst("token");

        if (StringUtils.hasText(token)) {
            return removeBearerPrefix(token);
        }

        List<String> authorizations = request.getHeaders().get(AuthConstants.AUTHORIZATION_HEADER);
        if (authorizations == null || authorizations.isEmpty()) {
            return null;
        }

        return removeBearerPrefix(authorizations.get(0));
    }

    private String removeBearerPrefix(String token) {
        if (!StringUtils.hasText(token)) {
            return null;
        }

        String value = token.trim();
        if (value.startsWith(AuthConstants.TOKEN_PREFIX)) {
            return value.substring(AuthConstants.TOKEN_PREFIX.length());
        }

        return value;
    }
}