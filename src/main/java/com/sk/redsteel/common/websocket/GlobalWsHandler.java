package com.sk.redsteel.common.websocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 全局 WebSocket 处理器
 *
 * @author zzy
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GlobalWsHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;

    /**
     * 用户连接：一个用户可以多端登录，所以 userId -> 多个 session
     */
    private static final Map<Long, Set<WebSocketSession>> USER_SESSIONS = new ConcurrentHashMap<>();

    /**
     * 总连接数
     */
    private static final AtomicInteger TOTAL_CONNECT_COUNT = new AtomicInteger(0);

    /**
     * 连接建立成功 (对应 @OnOpen)
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long userId = (Long) session.getAttributes().get(AuthHandshakeInterceptor.WS_USER_ID);
        String username = (String) session.getAttributes().get(AuthHandshakeInterceptor.WS_USERNAME);

        USER_SESSIONS.computeIfAbsent(userId, key -> ConcurrentHashMap.newKeySet()).add(session);

        int count = TOTAL_CONNECT_COUNT.incrementAndGet();
        log.info("WebSocket连接成功，userId={}，username={}，sessionId={}，当前连接数={}",
                userId, username, session.getId(), count);
    }

    /**
     * 收到消息 (对应 @OnMessage)
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        if (!StringUtils.hasText(payload)) {
            return;
        }

        Map<String, Object> messageMap;
        try {
            messageMap = objectMapper.readValue(payload, Map.class);
        } catch (Exception e) {
            log.warn("WebSocket消息JSON解析失败，payload={}", payload);
            send(session, WsResponse.error("ERROR", "消息格式错误"));
            return;
        }

        String type = String.valueOf(messageMap.get("type"));

        if ("PING".equalsIgnoreCase(type)) {
            send(session, WsResponse.heartbeat());
            return;
        }

        log.debug("收到WebSocket消息，sessionId={}，type={}，payload={}", session.getId(), type, payload);
    }

    /**
     * 连接关闭 (对应 @OnClose)
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = (Long) session.getAttributes().get(AuthHandshakeInterceptor.WS_USER_ID);
        String username = (String) session.getAttributes().get(AuthHandshakeInterceptor.WS_USERNAME);

        Set<WebSocketSession> sessions = USER_SESSIONS.get(userId);
        if (sessions != null) {
            sessions.remove(session);

            if (sessions.isEmpty()) {
                USER_SESSIONS.remove(userId);
            }
        }

        int count = TOTAL_CONNECT_COUNT.updateAndGet(value -> Math.max(0, value - 1));
        log.info("WebSocket连接关闭，userId={}，username={}，sessionId={}，status={}，当前连接数={}",
                userId, username, session.getId(), status, count);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        Long userId = (Long) session.getAttributes().get(AuthHandshakeInterceptor.WS_USER_ID);
        log.warn("WebSocket传输异常，userId={}，sessionId={}", userId, session.getId(), exception);
    }

    public void sendToUser(Long userId, Object message) {
        try {
            sendToUser(userId, objectMapper.writeValueAsString(message));
        } catch (JsonProcessingException e) {
            log.error("WebSocket消息序列化失败，userId={}", userId, e);
        }
    }

    public void sendToUser(Long userId, String message) {
        Set<WebSocketSession> sessions = USER_SESSIONS.get(userId);
        if (sessions == null || sessions.isEmpty()) {
            log.debug("WebSocket用户不在线，userId={}", userId);
            return;
        }

        for (WebSocketSession session : sessions) {
            sendText(session, message);
        }
    }

    public void sendToAll(Object message) {
        try {
            sendToAll(objectMapper.writeValueAsString(message));
        } catch (JsonProcessingException e) {
            log.error("WebSocket群发消息序列化失败", e);
        }
    }

    public void sendToAll(String message) {
        USER_SESSIONS.forEach((userId, sessions) -> {
            for (WebSocketSession session : sessions) {
                sendText(session, message);
            }
        });
    }

    private void send(WebSocketSession session, Object message) {
        try {
            sendText(session, objectMapper.writeValueAsString(message));
        } catch (JsonProcessingException e) {
            log.error("WebSocket消息序列化失败，sessionId={}", session.getId(), e);
        }
    }

    private void sendText(WebSocketSession session, String message) {
        if (session == null || !session.isOpen()) {
            return;
        }

        synchronized (session) {
            try {
                session.sendMessage(new TextMessage(message));
            } catch (IOException e) {
                log.error("WebSocket消息发送失败，sessionId={}", session.getId(), e);
            }
        }
    }
}